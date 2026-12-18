package com.microservices.food.controller;

import com.microservices.food.domain.MenuItem;
import com.microservices.food.domain.Restaurant;
import com.microservices.food.dto.CreateMenuItemRequest;
import com.microservices.food.dto.CreateRestaurantRequest;
import com.microservices.food.dto.MenuItemQuoteResponse;
import com.microservices.food.dto.RestaurantSummary;
import com.microservices.food.repository.MenuItemRepository;
import com.microservices.food.repository.RestaurantRepository;
import com.microservices.food.service.RestaurantQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantQueryService queryService;

    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@Valid @RequestBody CreateRestaurantRequest req) {
        Restaurant restaurant = Restaurant.builder()
                .restaurantName(req.name())
                .cuisine(req.cuisine())
                .open(true)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantRepository.save(restaurant));
    }

    @PostMapping("/{restaurantId}/items")
    public ResponseEntity<MenuItemQuoteResponse> addMenuItem(
            @PathVariable UUID restaurantId,
            @Valid @RequestBody CreateMenuItemRequest req) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + restaurantId));

        MenuItem item = MenuItem.builder()
                .restaurant(restaurant)
                .menuItemName(req.name())
                .unitPrice(req.unitPrice())
                .available(true)
                .build();
        menuItemRepository.save(item);

        return ResponseEntity.status(HttpStatus.CREATED).body(new MenuItemQuoteResponse(
                restaurant.getRestaurantId(), restaurant.getRestaurantName(), item.getMenuItemId(), item.getMenuItemName(), item.getUnitPrice(), true
        ));
    }

    @GetMapping("/{restaurantId}/items/{itemId}")
    public ResponseEntity<MenuItemQuoteResponse> getMenuItemQuote(
            @PathVariable UUID restaurantId,
            @PathVariable UUID itemId) {
        return ResponseEntity.ok(queryService.getValidatedItem(restaurantId, itemId));
    }

    @GetMapping
    public ResponseEntity<List<RestaurantSummary>> getAllRestaurants() {
        List<RestaurantSummary> list = restaurantRepository.findAll().stream()
                .map(r -> new RestaurantSummary(r.getRestaurantId(), r.getRestaurantName(), r.getCuisine(), r.isOpen()))
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{restaurantId}/items")
    public ResponseEntity<List<MenuItemQuoteResponse>> getRestaurantMenu(@PathVariable UUID restaurantId) {
        List<MenuItemQuoteResponse> items = menuItemRepository.findByRestaurantId(restaurantId).stream()
                .map(item -> new MenuItemQuoteResponse(
                        item.getRestaurant().getRestaurantId(),
                        item.getRestaurant().getRestaurantName(),
                        item.getMenuItemId(),
                        item.getMenuItemName(),
                        item.getUnitPrice(),
                        item.isAvailable() && item.getRestaurant().isOpen()
                ))
                .toList();
        return ResponseEntity.ok(items);
    }
}
