package com.microservices.food.service;

import com.microservices.food.domain.MenuItem;
import com.microservices.food.dto.MenuItemQuoteResponse;
import com.microservices.food.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RestaurantQueryService {

    private final MenuItemRepository menuItemRepository;

    @Transactional(readOnly = true)
    public MenuItemQuoteResponse getValidatedItem(UUID restaurantId, UUID itemId) {
        MenuItem item = menuItemRepository.findByIdAndRestaurantId(itemId, restaurantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Menu item '" + itemId + "' not found for restaurant '" + restaurantId + "'"));

        boolean isAvailable = item.isAvailable() && item.getRestaurant().isOpen();

        return new MenuItemQuoteResponse(
                item.getRestaurant().getRestaurantId(),
                item.getRestaurant().getRestaurantName(),
                item.getMenuItemId(),
                item.getMenuItemName(),
                item.getUnitPrice(),
                isAvailable
        );
    }
}
