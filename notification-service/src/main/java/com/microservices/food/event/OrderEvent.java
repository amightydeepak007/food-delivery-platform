package com.microservices.food.event;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Shared DTO record representing an order state change event.
 * Used for serialized communication across Kafka transaction clusters.
 */
public record OrderEvent(
    UUID orderId,
    UUID userId,
    UUID restaurantId,
    BigDecimal totalAmount,
    String status
) implements Serializable {}
