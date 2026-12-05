package com.microservices.food.controller;

import com.microservices.food.entity.Restaurant;
import com.microservices.food.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
class RestaurantController {
    private final RestaurantRepository repository;

    @PostMapping("/create")
    public Restaurant create(@RequestBody Restaurant restaurant) {
        return repository.save(restaurant);
    }

    @GetMapping("/{id}")
    public Restaurant getDetails(@PathVariable UUID id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Store not found"));
    }
}