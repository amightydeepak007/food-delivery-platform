package com.microservices.food.service;

import com.microservices.food.events.FoodOrderEvent;
import com.microservices.food.events.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentKafkaWorker {
    private final KafkaTemplate<String, FoodOrderEvent> kafkaTemplate;

    @KafkaListener(topics = KafkaTopics.RESTAURANT_ACCEPTED, groupId = "payment-group")
    public void onRestaurantAccepted(FoodOrderEvent e) throws InterruptedException {
        log.info("Processing payment for orderId={}", e.orderId());
        Thread.sleep(800);
        if (e.simulatePaymentFailure()) {
            publish(e, KafkaTopics.PAYMENT_FAILED, "PAYMENT_FAILED",
                    "Payment declined by bank -> Triggering Saga rollback");
            Thread.sleep(700);
            publish(e, KafkaTopics.ORDER_CANCELLED, "ORDER_CANCELLED",
                    "Saga Compensated: Kitchen prep cancelled & order voided");
            return;
        }
        publish(e, KafkaTopics.PAYMENT_COMPLETED, "PAYMENT_COMPLETED",
                "Payment of ₹" + e.totalAmount() + " captured successfully");
    }

    private void publish(FoodOrderEvent src, String topic, String status, String msg) {
        String key = src.orderId() != null ? src.orderId().toString() : UUID.randomUUID().toString();
        kafkaTemplate.send(topic, key, new FoodOrderEvent(
                UUID.randomUUID(), src.orderId(), src.userId(), src.customerName(), src.customerEmail(),
                src.restaurantId(), src.restaurantName(), src.itemName(), src.quantity(), src.totalAmount(),
                status, msg, null, null, null, src.simulateOutOfStock(), src.simulatePaymentFailure(), Instant.now()
        ));
    }
}
