package io.github.krysteq.neobank.fraud;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties("fraud")
public record FraudProperties(
        BigDecimal maxSingleAmount,
        BigDecimal dailyLimit,
        int maxTransfersPerMinute
) {
}
