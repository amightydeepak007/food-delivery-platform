package com.microservices.food.notification.dto;

import com.microservices.food.notification.enums.Channel;

import java.util.Map;
import java.util.UUID;

public record NotificationEvent(
        UUID notificationId,
        UUID userId,
        Channel channel,
        String recipient,
        String templateId,
        Map<String, Object> variables
) {}