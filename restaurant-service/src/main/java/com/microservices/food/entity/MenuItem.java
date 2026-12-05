package com.microservices.food.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "MENU_ITEMS")
@Data
@NoArgsConstructor
@AllArgsConstructor
class MenuItem extends Auditable implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "MENU_ID", nullable = false)
    private UUID menuId;

    @Column(name = "ITEM_NAME", unique = true, nullable = false)
    private String itemName;

    @Column(name = "ITEM_PRICE", nullable = false)
    private BigDecimal itemPrice;
}