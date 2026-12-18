package com.microservices.food.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "menu_items")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "MENU_ITEM_ID",updatable = false, nullable = false)
    private UUID menuItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @Column(name = "MENU_ITEM_NAME",updatable = true, nullable = false)
    private String menuItemName;

    @Column(name = "UNIT_PRICE",updatable = true, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "IS_AVAILABLE",updatable = true, nullable = true)
    private boolean available;
}
