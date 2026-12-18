package com.microservices.food.notification.dto;

import com.microservices.food.notification.enums.Channel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record NotificationRequest(
        @NotBlank String idempotencyKey,
        @NotBlank UUID userId,
        @NotNull Channel channel,
        @NotBlank String recipient,
        @NotBlank String templateId,
        Map<String, Object> variables
) {}