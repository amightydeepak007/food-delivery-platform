package com.microservices.food.notification.service;

import com.microservices.food.notification.domain.NotificationTemplate;
import com.microservices.food.notification.repository.TemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class TemplateRenderService {

    private final TemplateRepository templateRepository;

    @Cacheable(value = "templates", key = "#templateId")
    public NotificationTemplate getTemplate(String templateId) {
        return templateRepository.findByTemplateId(templateId)
                .orElseThrow(() -> new IllegalArgumentException("Template not found: " + templateId));
    }

    public RenderedMessage render(String templateId, Map<String, Object> variables) {
        NotificationTemplate template = getTemplate(templateId);
        String subject = template.getSubject();
        String body = template.getBody();

        if (variables != null) {
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                String placeholder = "[[${" + entry.getKey() + "}]]";
                String value = entry.getValue() != null ? entry.getValue().toString() : "";
                subject = subject.replace(placeholder, value);
                body = body.replace(placeholder, value);
            }
        }
        return new RenderedMessage(subject, body);
    }

    public record RenderedMessage(String subject, String body) {}
}
