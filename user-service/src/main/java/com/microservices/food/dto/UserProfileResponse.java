package com.microservices.food.dto;

import java.util.UUID;

public record UserProfileResponse(
            UUID userId,
            String userName,
            String email,
            String mobileName
    ) {}