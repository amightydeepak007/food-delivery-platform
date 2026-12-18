package com.microservices.food.dto;

import java.util.UUID;

public record RestaurantSummary(UUID id, String name, String cuisine, boolean open) {}