package com.microservices.food.repository;

import com.microservices.food.domain.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuItemRepository extends JpaRepository<MenuItem, UUID> {

    @Query("SELECT m FROM MenuItem m WHERE m.restaurant.restaurantId = :restaurantId")
    List<MenuItem> findByRestaurantId(@Param("restaurantId") UUID restaurantId);

    @Query("SELECT m FROM MenuItem m WHERE m.menuItemId = :menuItemId AND m.restaurant.restaurantId = :restaurantId")
    Optional<MenuItem> findByIdAndRestaurantId(@Param("menuItemId") UUID menuItemId, @Param("restaurantId") UUID restaurantId);

    List<MenuItem> findByRestaurant_RestaurantId(UUID restaurantId);
}
