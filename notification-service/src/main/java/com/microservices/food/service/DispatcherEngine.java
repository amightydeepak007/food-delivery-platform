package com.microservices.food.service;

import com.microservices.food.entity.NotificationLog;
import com.microservices.food.event.OrderEvent;
import com.microservices.food.repository.NotificationRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
class DispatcherEngine {
    private final NotificationRepository repository;
    private final ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public DispatcherEngine(NotificationRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "order-created", groupId = "notification-group")
    public void sendOrderAlert(OrderEvent data) {
        virtualExecutor.submit(() -> {
            String txt = "Order logged successfully: " + data.orderId() + ". Processing transaction details.";
            dispatch(data.orderId(), txt, "PUSH");
        });
    }

    @KafkaListener(topics = "payment-processed", groupId = "notification-group")
    public void sendPaymentAlert(OrderEvent data) {
        virtualExecutor.submit(() -> {
            String txt = "Payment verified successfully for Order: " + data.orderId() + ". Driver dispatch triggered.";
            dispatch(data.orderId(), txt, "EMAIL");
        });
    }

    private void dispatch(UUID orderId, String body, String type) {
        try {
            // Mock network latency for telecom SMS gateways
            Thread.sleep(600);
            
            NotificationLog tracking = new NotificationLog(null, orderId, body, type);
            repository.save(tracking);
            
            System.out.println("Alert processed (" + type + ") utilizing: " + Thread.currentThread());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}