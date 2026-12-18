package com.microservices.food.service;

import com.microservices.food.dto.CreateOrderRequest;
import com.microservices.food.dto.OrderResponse;
import com.microservices.food.dto.UserProfile;
import com.microservices.food.entity.Order;
import com.microservices.food.entity.OutboxEvent;
import com.microservices.food.events.FoodOrderEvent;
import com.microservices.food.events.KafkaTopics;
import com.microservices.food.infrastructure.RestaurantCatalogClient;
import com.microservices.food.repository.OrderRepository;
import com.microservices.food.repository.OutboxRepository;
import com.microservices.food.service.UserProfileClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderCommandService {

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final UserProfileClientService userClient;
    private final RestaurantCatalogClient restaurantClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public OrderResponse placeOrder(CreateOrderRequest req) {
        // 1. Validate & fetch authoritative customer details from user-service
        UserProfile userProfile = userClient.fetchUserProfile(req.userId());

        // 2. Validate & fetch authoritative restaurant/item pricing from restaurant-service
        var quote = restaurantClient.fetchItemQuote(req.restaurantId(), req.itemId());
        if (!quote.available() && !req.simulateOutOfStock()) {
            throw new IllegalStateException("Menu item is currently unavailable: " + quote.itemName());
        }

        // 3. Server-side price calculation
        BigDecimal totalAmount = quote.unitPrice().multiply(BigDecimal.valueOf(req.quantity()));

        // 4. Persist Order snapshot
        Order order = Order.builder()
                .userId(userProfile.userId())
                .customerName(userProfile.userName())
                .customerEmail(userProfile.email())
                .restaurantId(quote.restaurantId())
                .restaurantName(quote.restaurantName())
                .itemName(quote.itemName())
                .quantity(req.quantity())
                .totalAmount(totalAmount)
                .status("ORDER_CREATED")
                .lastMessage("Order placed & persisted via Transactional Outbox")
                .simulateOutOfStock(req.simulateOutOfStock())
                .simulatePaymentFailure(req.simulatePaymentFailure())
                .updatedAt(Instant.now())
                .build();

        orderRepository.save(order);

        // 5. Persist Transactional Outbox event atomically
        FoodOrderEvent event = new FoodOrderEvent(
                UUID.randomUUID(), order.getOrderId(), order.getUserId(),
                order.getCustomerName(), order.getCustomerEmail(),
                order.getRestaurantId(), order.getRestaurantName(),
                order.getItemName(), order.getQuantity(), order.getTotalAmount(),
                order.getStatus(), order.getLastMessage(),
                null, null, null,
                order.isSimulateOutOfStock(), order.isSimulatePaymentFailure(),
                Instant.now()
        );

        OutboxEvent outbox = OutboxEvent.builder()
                .aggregateId(order.getOrderId().toString())
                .topic(KafkaTopics.ORDER_CREATED)
                .payload(objectMapper.writeValueAsString(event))
                .published(false)
                .build();

        outboxRepository.save(outbox);

        return OrderResponse.from(order);
    }

    @Transactional
    public void updateOrderFromSaga(FoodOrderEvent event) {
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            order.setStatus(event.status());
            order.setLastMessage(event.message());
            if (event.riderName() != null) order.setRiderName(event.riderName());
            if (event.riderLat() != null) order.setRiderLat(event.riderLat());
            if (event.riderLng() != null) order.setRiderLng(event.riderLng());
            order.setUpdatedAt(Instant.now());
            orderRepository.save(order);
        });
    }
}
