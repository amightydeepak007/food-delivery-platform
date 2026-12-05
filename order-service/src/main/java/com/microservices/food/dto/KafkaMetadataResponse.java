package com.microservices.food.dto;

import com.microservices.food.event.OrderEvent;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KafkaMetadataResponse {
    private String status;
    private String topic;
    private int partition;
    private long offset;
    private long timestamp;
    private String messagePayload;
    private UUID orderId;
    private UUID userId;
    private UUID restaurantId;
    private BigDecimal totalAmount;
    private OrderEvent orderEvent;

    public KafkaMetadataResponse(String failed, Object o, int i, int i1, int i2, String s) {
    }
}