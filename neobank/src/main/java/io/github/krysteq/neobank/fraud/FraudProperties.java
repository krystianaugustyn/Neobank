package io.github.krysteq.neobank.fraud;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("fraud")
public record FraudProperties(

) {
}
