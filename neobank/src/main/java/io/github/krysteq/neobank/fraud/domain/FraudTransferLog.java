package io.github.krysteq.neobank.fraud.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="fraud_transfer_log")
public class FraudTransferLog {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID userId;

    private BigDecimal amount;

    private String currency;

    private Instant createdAt;

    protected FraudTransferLog() {}

    public FraudTransferLog(
            UUID userId,
            BigDecimal amount,
            String currency,
            Instant createdAt
    ) {
        this.userId = userId;
        this.amount = amount;
        this.currency = currency;
        this.createdAt = createdAt;
    }

}
