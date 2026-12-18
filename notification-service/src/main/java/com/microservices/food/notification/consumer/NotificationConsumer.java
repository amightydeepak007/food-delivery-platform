package com.microservices.food.notification.consumer;

import com.microservices.food.notification.domain.Notification;
import com.microservices.food.notification.dto.NotificationEvent;
import com.microservices.food.notification.enums.Channel;
import com.microservices.food.notification.enums.NotificationStatus;
import com.microservices.food.notification.provider.ChannelSender;
import com.microservices.food.notification.repository.NotificationRepository;
import com.microservices.food.notification.service.TemplateRenderService;
import org.springframework.kafka.annotation.BackOff;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.*;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
public class NotificationConsumer {

    private final NotificationRepository repository;
    private final TemplateRenderService templateService;
    private final Map<Channel, ChannelSender> senders;

    public NotificationConsumer(NotificationRepository repository,
                                TemplateRenderService templateService,
                                List<ChannelSender> senderList) {
        this.repository = repository;
        this.templateService = templateService;
        this.senders = senderList.stream()
                .collect(Collectors.toMap(ChannelSender::channel, Function.identity()));
    }

    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = ".dlq"
    )
    @KafkaListener(topics = {"notifications.email", "notifications.sms", "notifications.push"})
    public void consume(NotificationEvent event) throws Exception {
        Notification entity = repository.findById(event.notificationId()).orElse(null);
        if (entity == null || entity.getStatus() == NotificationStatus.SENT) {
            return;
        }

        var rendered = templateService.render(event.templateId(), event.variables());
        ChannelSender sender = senders.get(event.channel());
        if (sender == null) {
            throw new IllegalStateException("No provider configured for channel: " + event.channel());
        }

        sender.send(event.recipient(), rendered);

        entity.setStatus(NotificationStatus.SENT);
        repository.save(entity);
        log.info("Sent {} notification {}", event.channel(), event.notificationId());
    }

    @DltHandler
    public void handleDlt(NotificationEvent event) {
        log.error("Notification failed permanently: {}", event.notificationId());
        repository.findById(event.notificationId()).ifPresent(entity -> {
            entity.setStatus(NotificationStatus.FAILED);
            entity.setErrorMessage("Exhausted all Kafka retry attempts");
            repository.save(entity);
        });
    }
}
