package com.microservices.food.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ORDERS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order extends Auditable implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ORDER_ID",updatable = false, nullable = false)
    private UUID orderId;

    @Column(name = "USER_ID", nullable = false)
    private UUID userId;

    @Column(name = "RESTAURANT_ID",nullable = false)
    private UUID restaurantId;

    @Column(name = "TOTAL_AMT", nullable = true)
    private BigDecimal totalAmount;

    @Column(name = "STATUS", nullable = false)
    private String status; // PENDING, PAID, CANCELLED, OUT_FOR_DELIVERY
}