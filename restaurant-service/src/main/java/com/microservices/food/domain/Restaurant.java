package com.microservices.food.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "restaurants")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "RESTAURANT_ID",updatable = false, nullable = false)
    private UUID restaurantId;

    @Column(name = "RESTAURANT_NAME",updatable = true, nullable = false)
    private String restaurantName;

    @Column(name = "CUISINE",updatable = true, nullable = true)
    private String cuisine;

    @Column(name = "IS_OPEN",updatable = true, nullable = true)
    private boolean open;
}
