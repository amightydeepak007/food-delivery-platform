package com.microservices.food.notification.consumer;

import com.microservices.food.events.FoodOrderEvent;
import com.microservices.food.events.KafkaTopics;
import com.microservices.food.notification.dto.NotificationRequest;
import com.microservices.food.notification.enums.Channel;
import com.microservices.food.notification.service.NotificationProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSagaNotificationBridge {

    private final NotificationProducerService producerService;
    private static final UUID GUEST_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @KafkaListener(
            topics = {
                    KafkaTopics.ORDER_CREATED,
                    KafkaTopics.RESTAURANT_ACCEPTED,
                    KafkaTopics.PAYMENT_COMPLETED,
                    KafkaTopics.PAYMENT_FAILED,
                    KafkaTopics.ORDER_READY,
                    KafkaTopics.DELIVERY_ASSIGNED,
                    KafkaTopics.ORDER_DELIVERED,
                    KafkaTopics.ORDER_CANCELLED
            },
            groupId = "notification-saga-bridge"
    )
    public void onFoodOrderEvent(FoodOrderEvent event) {
        log.info("Bridging order event status={} orderId={} to notification pipeline", event.status(), event.orderId());

        String idempotencyKey = "saga-" + event.orderId() + "-" + event.status();
        String recipient = (event.customerEmail() != null && !event.customerEmail().isBlank())
                ? event.customerEmail()
                : "customer@foodpulse.local";

        NotificationRequest request = new NotificationRequest(
                idempotencyKey,
                event.userId() != null ? event.userId() : GUEST_USER_ID,
                Channel.EMAIL,
                recipient,
                "ORDER_STATUS_UPDATE",
                Map.of(
                        "customerName", event.customerName() != null ? event.customerName() : "Customer",
                        "orderId", String.valueOf(event.orderId()),
                        "restaurantName", event.restaurantName() != null ? event.restaurantName() : "",
                        "itemName", event.itemName() != null ? event.itemName() : "",
                        "quantity", String.valueOf(event.quantity()),
                        "totalAmount", String.valueOf(event.totalAmount()),
                        "status", event.status(),
                        "message", event.message() != null ? event.message() : ""
                )
        );

        producerService.enqueue(request);
    }
}
