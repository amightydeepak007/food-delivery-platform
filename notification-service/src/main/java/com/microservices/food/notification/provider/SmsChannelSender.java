package com.microservices.food.notification.provider;

import com.microservices.food.notification.enums.Channel;
import com.microservices.food.notification.service.TemplateRenderService.RenderedMessage;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SmsChannelSender implements ChannelSender {

    @Value("${notification.twilio.account-sid:}")
    private String accountSid;

    @Value("${notification.twilio.auth-token:}")
    private String authToken;

    @Value("${notification.twilio.from-number:}")
    private String fromNumber;

    @PostConstruct
    void init() {
        if (!accountSid.isBlank() && !authToken.isBlank()) {
            Twilio.init(accountSid, authToken);
        }
    }

    @Override
    public Channel channel() { return Channel.SMS; }

    @Override
    public void send(String recipient, RenderedMessage message) {
        Message.creator(new PhoneNumber(recipient), new PhoneNumber(fromNumber), message.body()).create();
    }
}
