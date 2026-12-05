    package com.microservices.food.controller;

    import com.microservices.food.dto.KafkaMetadataResponse;
    import com.microservices.food.entity.Order;
    import com.microservices.food.event.OrderEvent;
    import com.microservices.food.repository.OrderRepository;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.apache.kafka.clients.producer.RecordMetadata;
    import org.springframework.beans.factory.annotation.Value;
    import org.springframework.kafka.core.KafkaTemplate;
    import org.springframework.kafka.support.SendResult;
    import org.springframework.web.bind.annotation.*;

    import java.util.Map;
    import java.util.UUID;
    import java.util.concurrent.CompletableFuture;

    @Slf4j
    @RestController
    @RequestMapping("/api/orders")
    @RequiredArgsConstructor
    class OrderController {
        private final OrderRepository repository;
        private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
        @Value("${server.port}")
        private String serverPort;

        @PostMapping("/placeOrder")
        public KafkaMetadataResponse placeOrder(@RequestBody Order order) {
            order.setStatus("PENDING");
            Order persistedorder = repository.save(order);

            OrderEvent blueprint = new OrderEvent(persistedorder.getOrderId(), persistedorder.getUserId(),
                    persistedorder.getRestaurantId(), persistedorder.getTotalAmount(), persistedorder.getStatus());

            CompletableFuture<SendResult<String, OrderEvent>> orderPlacedFuture = kafkaTemplate.send("order-created-safe", persistedorder.getOrderId().toString(), blueprint);
            CompletableFuture<KafkaMetadataResponse> metadata = orderPlacedFuture.thenApply(orderRecord ->{
                RecordMetadata recordMetadata = orderRecord.getRecordMetadata();
                KafkaMetadataResponse kafkaMetadataResponse =  KafkaMetadataResponse.builder()
                        .status("SUCCESS")
                        .topic(recordMetadata.topic())
                        .partition(recordMetadata.partition())
                        .offset(recordMetadata.offset())
                        .timestamp(recordMetadata.timestamp())
                        .orderEvent(blueprint)
                        .build();
                log.info("Order successfully placed to Kafka server: {}", kafkaMetadataResponse);
                return kafkaMetadataResponse;
            }).exceptionally(ex -> {
                log.error("Kafka push failed: {}", ex.getMessage());
                return new KafkaMetadataResponse("FAILED", null, -1, -1, 0, "Failed to place order");
            });
            return metadata.join();
        }

        @GetMapping("/{id}")
        public Order getStatus(@PathVariable UUID id) {
            return repository.findById(id).orElseThrow(() -> new RuntimeException("Missing Order record"));
        }

        @GetMapping("/instance")
        public Map<String, String> getInstance() {
            return Map.of(
                    "service", "order-service",
                    "port", serverPort
            );
        }

    }
