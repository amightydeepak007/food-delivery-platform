package com.microservices.food.dto;

import com.microservices.food.entity.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        UUID userId,
        String customerName,
        String customerEmail,
        UUID restaurantId,
        String restaurantName,
        String itemName,
        int quantity,
        BigDecimal totalAmount,
        String status,
        String lastMessage,
        String riderName,
        Double riderLat,
        Double riderLng,
        Instant updatedAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getOrderId(),
                order.getUserId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getRestaurantId(),
                order.getRestaurantName(),
                order.getItemName(),
                order.getQuantity(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getLastMessage(),
                order.getRiderName(),
                order.getRiderLat(),
                order.getRiderLng(),
                order.getUpdatedAt()
        );
    }
}
