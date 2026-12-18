package com.microservices.food.notification.domain;

import com.microservices.food.notification.enums.Channel;
import com.microservices.food.notification.enums.NotificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "NOTIFICATION_ID",updatable = false, nullable = false)
    private UUID notificationId;

    @Column(name = "IDEMPOTENCY_KEY", nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Column(name = "USER_ID", nullable = false, length = 64)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Channel channel;

    @Column(name = "RECIPIENT", nullable = false)
    private String recipient;

    @Column(name = "TEMPLATE_ID", nullable = false, length = 50)
    private String templateId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationStatus status;

    @Column(name = "ERROR_MESSAGE", columnDefinition = "TEXT")
    private String errorMessage;

    @Builder.Default
    private Instant createdAt = Instant.now();
}
