package com.microservices.food.service;

import com.microservices.food.events.FoodOrderEvent;
import com.microservices.food.events.KafkaTopics;
import org.springframework.kafka.annotation.KafkaListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class UserLoyaltyWorker {
    private final Map<UUID, Integer> loyaltyPoints = new ConcurrentHashMap<>();

    @KafkaListener(topics = KafkaTopics.ORDER_DELIVERED, groupId = "user-loyalty-group")
    public void onOrderDelivered(FoodOrderEvent e) {
        if (e.userId() == null) {
            log.warn("Skipping loyalty points: missing userId on order {}", e.orderId());
            return;
        }

        int earned = Math.max(10, e.totalAmount().intValue() / 10);
        int total = loyaltyPoints.merge(e.userId(), earned, Integer::sum);
        log.info("Awarded {} loyalty points to user {} ({}) - Total: {}", earned, e.userId(), e.customerName(), total);
    }
}
