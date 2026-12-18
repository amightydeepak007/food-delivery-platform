package com.microservices.food.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FoodOrderEvent(
        UUID eventId,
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
        String message,
        String riderName,
        Double riderLat,
        Double riderLng,
        boolean simulateOutOfStock,
        boolean simulatePaymentFailure,
        Instant timestamp
) {}
