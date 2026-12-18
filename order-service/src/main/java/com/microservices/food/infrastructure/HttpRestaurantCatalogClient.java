package com.microservices.food.infrastructure;

import com.microservices.food.dto.ItemQuote;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.UUID;

@Component
public class HttpRestaurantCatalogClient implements RestaurantCatalogClient {

    private final RestClient restClient;

    public HttpRestaurantCatalogClient(LoadBalancerInterceptor loadBalancerInterceptor) {
        var requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(2))
                        .build()
        );
        requestFactory.setReadTimeout(Duration.ofSeconds(3));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl("http://RESTAURANT-SERVICE")
                .requestInterceptor(loadBalancerInterceptor)
                .build();
    }

    @Override
    @CircuitBreaker(name = "restaurantService", fallbackMethod = "fallbackQuote")
    public ItemQuote fetchItemQuote(UUID restaurantId, UUID itemId) {
        return restClient.get()
                .uri("/api/restaurants/{restaurantId}/items/{itemId}", restaurantId, itemId)
                .retrieve()
                .body(ItemQuote.class);
    }

    ItemQuote fallbackQuote(UUID restaurantId, UUID itemId, Throwable ex) {
        throw new IllegalStateException("Restaurant catalog unavailable for verification: " + ex.getMessage(), ex);
    }
}