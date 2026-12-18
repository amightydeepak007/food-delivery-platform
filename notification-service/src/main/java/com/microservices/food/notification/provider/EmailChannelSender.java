package com.microservices.food.notification.provider;

import com.microservices.food.notification.enums.Channel;
import com.microservices.food.notification.service.TemplateRenderService.RenderedMessage;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailChannelSender implements ChannelSender {

    private final JavaMailSender mailSender;

    @Value("${notification.email.from:noreply@example.com}")
    private String fromAddress;

    @Override
    public Channel channel() { return Channel.EMAIL; }

    @Override
    public void send(String recipient, RenderedMessage message) throws Exception {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        helper.setFrom(fromAddress);
        helper.setTo(recipient);
        helper.setSubject(message.subject());
        helper.setText(message.body(), true);
        mailSender.send(mimeMessage);
    }
}
