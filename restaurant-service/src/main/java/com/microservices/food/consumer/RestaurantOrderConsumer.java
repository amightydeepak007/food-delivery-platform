package com.microservices.food.consumer;

import com.microservices.food.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RestaurantOrderConsumer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "payment-processed", groupId = "restaurant-group")
    public void acceptKitchenOrder(OrderEvent pipeline) {
        // 1. Only process if the payment actually succeeded
        if (!"PAID".equalsIgnoreCase(pipeline.status())) {
            log.info("RestaurantService -> Skipping order {} due to failed payment.", pipeline.orderId());
            return;
        }

        log.info("RestaurantService -> Received paid order {}. Sent to kitchen for preparation.", pipeline.orderId());

        // 2. Simulate kitchen preparation time, then send update
        simulateCooking();

        // 3. Broadcast to a new topic that the food is ready for pickup
        OrderEvent foodReadyEvent = new OrderEvent(
            pipeline.orderId(), pipeline.userId(), pipeline.restaurantId(), pipeline.totalAmount(), "FOOD_READY"
        );
        
        kafkaTemplate.send("restaurant-food-ready", pipeline.orderId().toString(), foodReadyEvent);
        log.info("RestaurantService -> Food is ready! Broadcasted to 'restaurant-food-ready' topic.");
    }

    private void simulateCooking() {
        try {
            Thread.sleep(2000); // Mock 2 seconds of cooking time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
