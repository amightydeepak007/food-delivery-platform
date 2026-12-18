package com.microservices.food.consumer;

import com.microservices.food.events.FoodOrderEvent;
import com.microservices.food.events.KafkaTopics;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RestaurantKafkaWorker {
    private final KafkaTemplate<String, FoodOrderEvent> kafkaTemplate;

    @KafkaListener(topics = KafkaTopics.ORDER_CREATED, groupId = "restaurant-group")
    public void onOrderCreated(FoodOrderEvent e) throws InterruptedException {
        Thread.sleep(800);
        if (e.simulateOutOfStock()) {
            publish(e, KafkaTopics.ORDER_CANCELLED, "ORDER_CANCELLED",
                    "Restaurant rejected: " + e.itemName() + " is out of stock");
            return;
        }
        publish(e, KafkaTopics.RESTAURANT_ACCEPTED, "RESTAURANT_ACCEPTED",
                e.restaurantName() + " accepted order & locked ingredients");
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "restaurant-group")
    public void onPaymentCompleted(FoodOrderEvent e) throws InterruptedException {
        Thread.sleep(1000);
        publish(e, KafkaTopics.ORDER_READY, "ORDER_READY",
                "Chef finished preparing " + e.quantity() + "x " + e.itemName() + " — ready for pickup");
    }

    private void publish(FoodOrderEvent src, String topic, String status, String msg) {
        kafkaTemplate.send(topic, src.orderId().toString(), new FoodOrderEvent(
                UUID.randomUUID(), src.orderId(), src.userId(), src.customerName(), src.customerEmail(),
                src.restaurantId(), src.restaurantName(), src.itemName(), src.quantity(), src.totalAmount(),
                status, msg, null, null, null, src.simulateOutOfStock(), src.simulatePaymentFailure(), Instant.now()
        ));
    }
}
