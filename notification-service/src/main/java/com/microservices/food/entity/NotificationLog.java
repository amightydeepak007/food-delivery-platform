package com.microservices.food.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "NOTIFICATION_LOG")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLog extends Auditable implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "NOTIFICATION_ID", nullable = false)
    private UUID notificationId;

    @Column(name = "ORDER_ID", nullable = false)
    private UUID orderId;

    @Column(name = "ALERT_TXT", nullable = false)
    private String alertText;

    @Column(name = "GATEWAY_CHANNEL", nullable = false)
    private String gatewayChannel;
}