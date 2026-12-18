package com.microservices.food.service;

import com.microservices.food.dto.UserProfile;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class HttpUserProfileClientServiceImpl implements UserProfileClientService {

    private final RestClient restClient;

    public HttpUserProfileClientServiceImpl(RestClient.Builder loadBalancedBuilder) {
        this.restClient = loadBalancedBuilder
                .baseUrl("http://USER-SERVICE")
                .build();
    }

    @Override
    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackProfile")
    public UserProfile fetchUserProfile(UUID userId) {
        return restClient.get()
                .uri("/api/users/{userId}", userId)
                .retrieve()
                .body(UserProfile.class);
    }

    private UserProfile fallbackProfile(String userId, Throwable ex) {
        throw new IllegalStateException("User service unavailable or user not found: " + userId, ex);
    }
}
