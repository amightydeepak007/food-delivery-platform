package com.microservices.food.notification.provider;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.microservices.food.notification.enums.Channel;
import com.microservices.food.notification.service.TemplateRenderService;
import org.springframework.stereotype.Component;

@Component
public class PushChannelSender implements ChannelSender {

    @Override
    public Channel channel() { return Channel.PUSH; }

    @Override
    public void send(String deviceToken, TemplateRenderService.RenderedMessage message) throws Exception {
        Message fcmMessage = Message.builder()
                .setToken(deviceToken)
                .setNotification(Notification.builder()
                        .setTitle(message.subject())
                        .setBody(message.body())
                        .build())
                .build();
        FirebaseMessaging.getInstance().send(fcmMessage);
    }
}
