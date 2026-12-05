package com.microservices.food.entity;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "PAYMENT")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment extends Auditable implements Serializable  {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PAYMENT_ID", updatable = false, nullable = false)
    private UUID paymentId;

    @Column(name = "ORDER_ID", updatable = false, nullable = false)
    private UUID orderId;

    @Column(name = "TRANSACTION_STATUS", nullable = false)
    private String transactionStatus;
}