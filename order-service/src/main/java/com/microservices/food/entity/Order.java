package com.microservices.food.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ORDERS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order extends Auditable implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ORDER_ID",updatable = false, nullable = false)
    private UUID orderId;

    @Column(name = "USER_ID")
    private UUID userId;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "CUSTOMER_EMAIL")
    private String customerEmail;

    @Column(name = "RESTAURANT_ID")
    private UUID restaurantId;

    @Column(name = "RESTAURANT_NAME")
    private String restaurantName;

    @Column(name = "ITEM_NAME")
    private String itemName;

    @Column(name = "QUANTITY")
    private int quantity;

    @Column(name = "TOTAL_AMOUNT")
    private BigDecimal totalAmount;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "LAST_MSG")
    private String lastMessage;

    @Column(name = "RIDER_NAME",  nullable = true)
    private String riderName;

    @Column(name = "RIDER_LAT")
    private Double riderLat;

    @Column(name = "RIDER_LNG")
    private Double riderLng;

    @Column(name = "SIMULATE_OUT_STOCK")
    private boolean simulateOutOfStock;

    @Column(name = "SIMULATE_PAY_FAILURE")
    private boolean simulatePaymentFailure;

    @Builder.Default
    private Instant updatedAt = Instant.now();
}