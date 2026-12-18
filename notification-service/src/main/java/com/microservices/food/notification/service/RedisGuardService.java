package com.microservices.food.notification.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RedisGuardService {

    private static final UUID GUEST_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    private final StringRedisTemplate redisTemplate;

    public boolean acquireIdempotencyLock(String idempotencyKey) {
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent("notif:idem:" + idempotencyKey, "1", Duration.ofHours(24));
        return Boolean.TRUE.equals(acquired);
    }

    public boolean isRateLimited(UUID userId, int maxPerHour) {
        if (userId == null || GUEST_USER_ID.equals(userId)) {
            return false;
        }

        String key = "notif:rate:" + userId;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && (count == 1 || Long.valueOf(-1L).equals(redisTemplate.getExpire(key)))) {
            redisTemplate.expire(key, Duration.ofHours(1));
        }
        return count != null && count > maxPerHour;
    }
}
