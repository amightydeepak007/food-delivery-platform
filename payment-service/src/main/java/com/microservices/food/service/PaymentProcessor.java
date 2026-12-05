package com.microservices.food.service;

import com.microservices.food.entity.Payment;
import com.microservices.food.event.OrderEvent;
import com.microservices.food.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.kafka.annotation.BackOff;

@Service
@RequiredArgsConstructor
@Slf4j
class PaymentProcessor {

        private final PaymentRepository repository;
        private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @RetryableTopic(attempts = "4",backOff = @BackOff(delay = 2000, multiplier = 2.0, maxDelay = 10000))
    @KafkaListener(topics = "order-created-safe", groupId = "payment-group")
        public void executePayment(OrderEvent pipeline) {

            log.info(
                    "Processing payment for orderId={}",
                    pipeline.orderId()
            );

            boolean paymentSuccess =
                    chargeCreditCard(pipeline.totalAmount());

            if (!paymentSuccess) {
                throw new RuntimeException(
                        "Payment failed for orderId="
                                + pipeline.orderId()
                );
            }

            Payment payment = new Payment(
                    null,
                    pipeline.orderId(),
                    "COMPLETED"
            );

            repository.save(payment);

            OrderEvent callback = new OrderEvent(
                    pipeline.orderId(),
                    pipeline.userId(),
                    pipeline.restaurantId(),
                    pipeline.totalAmount(),
                    "PAID"
            );

            kafkaTemplate.send(
                    "payment-processed",
                    pipeline.orderId().toString(),
                    callback
            );
        }

        @DltHandler
        public void handleDlt(OrderEvent pipeline) {

            log.error(
                    "Payment permanently failed. orderId={}",
                    pipeline.orderId()
            );

            Payment failedPayment = new Payment(
                    null,
                    pipeline.orderId(),
                    "FAILED"
            );

            repository.save(failedPayment);

            OrderEvent failureCallback = new OrderEvent(
                    pipeline.orderId(),
                    pipeline.userId(),
                    pipeline.restaurantId(),
                    pipeline.totalAmount(),
                    "PAYMENT_FAILED"
            );

            kafkaTemplate.send(
                    "payment-processed",
                    pipeline.orderId().toString(),
                    failureCallback
            );
        }

        private boolean chargeCreditCard(
                java.math.BigDecimal amount) {

            return false;
        }
}
