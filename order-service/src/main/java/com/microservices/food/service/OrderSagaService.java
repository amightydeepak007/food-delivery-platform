package com.microservices.food.service;

import com.microservices.food.entity.Order;
import com.microservices.food.entity.OutboxEvent;
import com.microservices.food.events.FoodOrderEvent;
import com.microservices.food.events.KafkaTopics;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSagaService {

    private final EntityManager em;
    private final KafkaTemplate<String, FoodOrderEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        return emitter;
    }

    public void broadcast(FoodOrderEvent event) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name("food-event").data(event));
            } catch (IOException e) {
                emitters.remove(emitter);
            }
        }
    }

    @Transactional
    @SneakyThrows
    public Order createOrder(Order order) {
        order.setStatus("ORDER_CREATED");
        order.setLastMessage("Order placed & persisted via Transactional Outbox");
        order.setUpdatedAt(Instant.now());
        em.persist(order);

        FoodOrderEvent event = new FoodOrderEvent(
                UUID.randomUUID(), order.getOrderId(), order.getUserId(), order.getCustomerName(),
                order.getCustomerEmail(), order.getRestaurantId(), order.getRestaurantName(),
                order.getItemName(), order.getQuantity(), order.getTotalAmount(),
                "ORDER_CREATED", order.getLastMessage(), null, null, null,
                order.isSimulateOutOfStock(), order.isSimulatePaymentFailure(), Instant.now()
        );

        em.persist(OutboxEvent.builder()
                .aggregateId(order.getOrderId().toString())
                .topic(KafkaTopics.ORDER_CREATED)
                .payload(objectMapper.writeValueAsString(event))
                .published(false)
                .build());
        return order;
    }

    @Scheduled(fixedDelay = 250)
    @Transactional
    public void flushOutbox() {
        List<OutboxEvent> pending = em.createQuery(
                        "SELECT o FROM OutboxEvent o WHERE o.published = false ORDER BY o.createdAt ASC", OutboxEvent.class)
                .setMaxResults(50).getResultList();
        for (OutboxEvent outbox : pending) {
            try {
                FoodOrderEvent event = objectMapper.readValue(outbox.getPayload(), FoodOrderEvent.class);
                kafkaTemplate.send(outbox.getTopic(), outbox.getAggregateId(), event).get();
                outbox.setPublished(true);
                broadcast(event);
            } catch (Exception e) {
                log.error("Failed to flush outbox event id={}: {}", outbox.getOutboxEventId(), e.getMessage(), e);
            }
        }
    }

    // Listens to all downstream Kafka topics to update Order read-model & push live to UI
    @KafkaListener(topics = {
            KafkaTopics.RESTAURANT_ACCEPTED, KafkaTopics.PAYMENT_COMPLETED,
            KafkaTopics.PAYMENT_FAILED, KafkaTopics.ORDER_READY,
            KafkaTopics.DELIVERY_ASSIGNED, KafkaTopics.RIDER_LOCATION,
            KafkaTopics.ORDER_DELIVERED, KafkaTopics.ORDER_CANCELLED
    })
    @Transactional
    public void onDownstreamEvent(FoodOrderEvent event) {
        Order order = em.find(Order.class, event.orderId());
        if (order != null) {
            order.setStatus(event.status());
            order.setLastMessage(event.message());
            if (event.riderName() != null) order.setRiderName(event.riderName());
            if (event.riderLat() != null) order.setRiderLat(event.riderLat());
            if (event.riderLng() != null) order.setRiderLng(event.riderLng());
            order.setUpdatedAt(Instant.now());
        }
        broadcast(event);
    }

    public List<Order> recentOrders() {
        return em.createQuery("SELECT o FROM Order o ORDER BY o.updatedAt DESC", Order.class)
                .setMaxResults(20).getResultList();
    }
}
