package com.microservices.food.events;

public final class KafkaTopics {
    private KafkaTopics() {}

    public static final String ORDER_CREATED = "order.created";
    public static final String RESTAURANT_ACCEPTED = "restaurant.accepted";
    public static final String RESTAURANT_REJECTED = "restaurant.rejected";
    public static final String PAYMENT_COMPLETED = "payment.completed";
    public static final String PAYMENT_FAILED = "payment.failed";
    public static final String ORDER_READY = "order.ready_for_pickup";
    public static final String DELIVERY_ASSIGNED = "delivery.assigned";
    public static final String RIDER_LOCATION = "rider.location.updated";
    public static final String ORDER_DELIVERED = "order.delivered";
    public static final String ORDER_CANCELLED = "order.cancelled";
}