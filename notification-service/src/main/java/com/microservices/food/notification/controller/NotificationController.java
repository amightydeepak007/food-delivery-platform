package com.microservices.food.notification.controller;

import com.microservices.food.notification.domain.Notification;
import com.microservices.food.notification.dto.NotificationRequest;
import com.microservices.food.notification.service.NotificationProducerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationProducerService producerService;

    @PostMapping
    public ResponseEntity<?> send(@Valid @RequestBody NotificationRequest request) {
        Notification saved = producerService.enqueue(request);
        return ResponseEntity.accepted().body(Map.of(
                "notificationId", saved.getNotificationId(),
                "status", saved.getStatus()
        ));
    }
}
