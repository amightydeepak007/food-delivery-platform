package com.microservices.food.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateOrderRequest(
        @NotBlank UUID userId,
        @NotBlank UUID restaurantId,
        @NotBlank UUID itemId,
        @Min(1) int quantity,
        boolean simulateOutOfStock,
        boolean simulatePaymentFailure
) {}
