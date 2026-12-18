package com.microservices.food.notification.provider;

import com.microservices.food.notification.enums.Channel;
import com.microservices.food.notification.service.TemplateRenderService.RenderedMessage;

public interface ChannelSender {
    Channel channel();
    void send(String recipient, RenderedMessage message) throws Exception;
}
