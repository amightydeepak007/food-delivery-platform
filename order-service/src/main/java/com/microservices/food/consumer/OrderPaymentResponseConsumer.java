package com.microservices.food.consumer;

import com.microservices.food.entity.Order;
import com.microservices.food.event.OrderEvent;
import com.microservices.food.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderPaymentResponseConsumer {

    private final OrderRepository orderRepository;

    @Transactional
    @KafkaListener(topics = "payment-processed", groupId = "order-payment-group")
    public void handlePaymentCallback(OrderEvent callbackData) {
        log.info("OrderPaymentResponseConsumer -> Received payment response for Order ID: {} with Status: {}", 
                callbackData.orderId(), callbackData.status());

        Order order = orderRepository.findById(callbackData.orderId())
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + callbackData.orderId()));

        if ("PAID".equalsIgnoreCase(callbackData.status())) {
            order.setStatus("CONFIRMED"); // Or "PAID"
            log.info("Order ID: {} status successfully updated to CONFIRMED.", callbackData.orderId());
            
        } else if ("PAYMENT_FAILED".equalsIgnoreCase(callbackData.status())) {
            order.setStatus("CANCELLED");
            log.warn("Order ID: {} status updated to CANCELLED due to payment failure.", callbackData.orderId());
        }
    }
}
