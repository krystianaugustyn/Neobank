package io.github.krysteq.neobank.common.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ratelimit")
public record RateLimitProperties (
        int authPerMinute,
        int apiPerMinute
) {}
