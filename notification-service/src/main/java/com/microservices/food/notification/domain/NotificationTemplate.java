package com.microservices.food.notification.domain;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "notification_templates")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationTemplate implements Serializable {
    @Id
    @Column(name = "NOTIFICATION_TEMPLATE_ID", length = 50)
    private UUID notificationTemplateId; // e.g., "ORDER_SHIPPED"

    @Column(name = "TEMPLATE_ID", nullable = false)
    private String templateId;

    @Column(name = "SUBJECT", nullable = false)
    private String subject; // Used for Email/Push title

    @Column(name = "BODY", nullable = false, columnDefinition = "TEXT")
    private String body; // e.g., "Hi [[${name}]], order #[[${orderId}]] has shipped!"
}
