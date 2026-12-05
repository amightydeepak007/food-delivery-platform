package com.microservices.food.event;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderEvent(
    UUID orderId,
    UUID userId,
    UUID restaurantId,
    BigDecimal totalAmount,
    String status
) implements Serializable {}
