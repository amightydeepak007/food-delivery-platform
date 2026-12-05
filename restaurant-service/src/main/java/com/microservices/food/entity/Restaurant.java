package com.microservices.food.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "RESTAURANTS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant extends Auditable implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "RESTAURANT_ID", updatable = false, nullable = false)
    private UUID restaurantId;

    @Column(name = "RESTAURANT_NAME", unique = true, nullable = false)
    private String restaurantName;

    @Column(name = "OPEN_HOURS", nullable = true)
    private String openHours;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "RESTAURANT_ID")
    private List<MenuItem> menu;
}