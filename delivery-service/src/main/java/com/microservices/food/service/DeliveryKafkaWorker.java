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
public class DeliveryKafkaWorker {
    private final KafkaTemplate<String, FoodOrderEvent> kafkaTemplate;

    @KafkaListener(topics = KafkaTopics.ORDER_READY, groupId = "delivery-group")
    public void onOrderReady(FoodOrderEvent e) throws InterruptedException {
        log.info("Order ready for delivery: orderId={}", e.orderId());
        String rider = "Vikram (Bike #BR-06-4821)";
        Thread.sleep(700);
        publish(e, KafkaTopics.DELIVERY_ASSIGNED, "DELIVERY_ASSIGNED",
                "Rider " + rider + " picked up order from " + e.restaurantName(), rider, 26.1209, 85.3647);

        double[][] waypoints = {{26.1235, 85.3680}, {26.1268, 85.3712}, {26.1295, 85.3740}};
        for (int i = 0; i < waypoints.length; i++) {
            Thread.sleep(900);
            publish(e, KafkaTopics.RIDER_LOCATION, "OUT_FOR_DELIVERY",
                    "Live GPS Ping #" + (i + 1) + ": Rider en route (" + waypoints[i][0] + ", " + waypoints[i][1] + ")",
                    rider, waypoints[i][0], waypoints[i][1]);
        }

        Thread.sleep(800);
        publish(e, KafkaTopics.ORDER_DELIVERED, "DELIVERED",
                "Order delivered to " + e.customerName() + " by " + rider, rider, 26.1295, 85.3740);
        log.info("Order delivered: orderId={}", e.orderId());
    }

    private void publish(FoodOrderEvent src, String topic, String status, String msg, String rider, Double lat, Double lng) {
        String key = src.orderId() != null ? src.orderId().toString() : UUID.randomUUID().toString();
        kafkaTemplate.send(topic, key, new FoodOrderEvent(
                UUID.randomUUID(), src.orderId(), src.userId(), src.customerName(), src.customerEmail(),
                src.restaurantId(), src.restaurantName(), src.itemName(), src.quantity(), src.totalAmount(),
                status, msg, rider, lat, lng, src.simulateOutOfStock(), src.simulatePaymentFailure(), Instant.now()
        ));
    }
}
