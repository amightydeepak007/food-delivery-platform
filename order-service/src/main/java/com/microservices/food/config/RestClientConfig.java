package com.microservices.food.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    // Plain RestClient.Builder (no @LoadBalanced, so Eureka Client works directly)
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}
