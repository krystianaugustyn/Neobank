package io.github.krysteq.neobank.fx.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="exchange_rates")
public class ExchangeRate {

    @Id
    @GeneratedValue
    private UUID id;

    private String baseCurrency;

    private String quoteCurrency;

    private BigDecimal rate;

    private Instant updatedAt;

    protected ExchangeRate() {}

    public ExchangeRate(
            String baseCurrency,
            String quoteCurrency,
            BigDecimal rate
    ) {
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.rate = rate;
        this.updatedAt = Instant.now();
    }

    public BigDecimal getRate() {
        return rate;
    }
}
