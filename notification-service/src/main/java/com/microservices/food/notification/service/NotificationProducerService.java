package com.microservices.food.notification.service;

import com.microservices.food.notification.domain.Notification;
import com.microservices.food.notification.repository.NotificationRepository;
import com.microservices.food.notification.dto.NotificationEvent;
import com.microservices.food.notification.dto.NotificationRequest;
import com.microservices.food.notification.enums.NotificationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationProducerService {

    private final NotificationRepository repository;
    private final RedisGuardService redisGuard;
    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    @Transactional
    public Notification enqueue(NotificationRequest req) {
        if (!redisGuard.acquireIdempotencyLock(req.idempotencyKey())) {
            return repository.findByIdempotencyKey(req.idempotencyKey())
                    .orElseThrow(() -> new IllegalStateException("Duplicate request in flight"));
        }

        if (redisGuard.isRateLimited(req.userId(), 20)) {
            throw new IllegalStateException("Rate limit exceeded for user: " + req.userId());
        }

        Notification entity = repository.save(Notification.builder()
                .idempotencyKey(req.idempotencyKey())
                .userId(req.userId())
                .channel(req.channel())
                .recipient(req.recipient())
                .templateId(req.templateId())
                .payload(req.variables())
                .status(NotificationStatus.PENDING)
                .build());

        String topic = "notifications." + req.channel().name().toLowerCase();
        NotificationEvent event = new NotificationEvent(
                entity.getNotificationId(), entity.getUserId(), entity.getChannel(),
                entity.getRecipient(), entity.getTemplateId(), entity.getPayload()
        );

        String partitionKey = req.userId() != null ? req.userId().toString() : null;
        kafkaTemplate.send(topic, partitionKey, event);
        return entity;
    }
}
