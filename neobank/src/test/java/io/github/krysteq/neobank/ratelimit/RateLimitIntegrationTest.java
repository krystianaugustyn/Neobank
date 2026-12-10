package io.github.krysteq.neobank.ratelimit;

import io.github.krysteq.neobank.AbstractIntegrationTest;
import io.github.krysteq.neobank.common.ratelimit.RateLimitService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RateLimitIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private RateLimitService rateLimitService;

    @Test
    void blocksRequestsAboveLimit() {
        String key = "test:" + UUID.randomUUID();

        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimitService.tryAcquire(key, 5));
        }
        assertFalse(rateLimitService.tryAcquire(key, 5));
    }
}