package com.microservices.food.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ORDER_ID",updatable = false, nullable = false)
    private UUID outboxEventId;

    @Column(name = "AGGREGATED_ID",nullable = false)
    private String aggregateId;

    @Column(name = "TOPIC",nullable = false)
    private String topic;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(name = "PUBLISHED",nullable = false)
    private boolean published;

    @Builder.Default
    private Instant createdAt = Instant.now();
}
