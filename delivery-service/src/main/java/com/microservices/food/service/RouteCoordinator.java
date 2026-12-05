package com.microservices.food.service;

import com.microservices.food.entity.Delivery;
import com.microservices.food.event.OrderEvent;
import com.microservices.food.repository.DeliveryRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
class RouteCoordinator {
    private final DeliveryRepository repository;
    // Native high-efficiency lightweight thread pool 
    private final ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public RouteCoordinator(DeliveryRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "payment-processed", groupId = "delivery-group")
    public void assignDriver(OrderEvent message) {
        virtualExecutor.submit(() -> {
            try {
                // Simulate intensive math processing for GPS mapping delays
                Thread.sleep(1200);
                
                Delivery task = new Delivery(null, message.orderId(), UUID.randomUUID(),
                        40.7128, -74.0060, "DRIVER_ASSIGNED");
                repository.save(task);
                
                System.out.println("Route processing optimized asynchronously on Virtual Thread: " + Thread.currentThread());
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        });
    }
}