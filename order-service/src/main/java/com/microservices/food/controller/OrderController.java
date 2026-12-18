package com.microservices.food.controller;

import com.microservices.food.entity.Order;
import com.microservices.food.service.OrderSagaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderSagaService sagaService;

    @PostMapping
    public Order create(@RequestBody Order req) {
        return sagaService.createOrder(req);
    }

    @GetMapping
    public List<Order> list() {
        return sagaService.recentOrders();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return sagaService.subscribe();
    }
}
