package com.microservices.food.infrastructure;

import com.microservices.food.dto.ItemQuote;

import java.util.UUID;

public interface RestaurantCatalogClient {
    ItemQuote fetchItemQuote(UUID restaurantId, UUID itemId);
}