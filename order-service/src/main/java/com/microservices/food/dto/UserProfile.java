package com.microservices.food.dto;

import java.util.UUID;

public record UserProfile(
            UUID userId,
            String userName,
            String email,
            String mobile
    ) {}