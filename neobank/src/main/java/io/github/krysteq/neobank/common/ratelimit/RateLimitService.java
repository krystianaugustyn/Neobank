package io.github.krysteq.neobank.common.ratelimit;

import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.time.Instant;

@Service
public class RateLimitService {

    private final StringRedisTemplate redis;

    public RateLimitService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean tryAcquire(String key, int limit) {

        String createdKey = "rl:" + key + ":" + Instant.now().getEpochSecond() / 60;

        Long count = redis.opsForValue().increment(createdKey);

        if (count == 1) {
            redis.expire(createdKey, Duration.ofSeconds(70));
        }

        return count <= limit;
    }
}
