package com.microservices.food.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "DELIVERY")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Delivery extends Auditable implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "DELIVERY_ID", updatable = false, nullable = false)
    private UUID deliveryId;

    @Column(name = "ORDER_ID", nullable = false)
    private UUID orderId;

    @Column(name = "DRIVER_ID", nullable = false)
    private UUID driverId;

    @Column(name = "CURRENT_LATITUDE", nullable = true)
    private double currentLat;

    @Column(name = "CURRENT_LOCATION", nullable = false)
    private double currentLon;

    @Column(name = "STATUS", nullable = false)
    private String status;
}