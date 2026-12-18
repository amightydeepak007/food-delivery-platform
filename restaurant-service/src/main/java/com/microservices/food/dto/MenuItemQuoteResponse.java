package com.microservices.food.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record MenuItemQuoteResponse(
            UUID restaurantId,
            String restaurantName,
            UUID itemId,
            String itemName,
            BigDecimal unitPrice,
            boolean available
    ) {}