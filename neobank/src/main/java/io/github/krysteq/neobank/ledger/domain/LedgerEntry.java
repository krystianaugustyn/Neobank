package io.github.krysteq.neobank.ledger.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="ledger_entries")
public class LedgerEntry {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID transactionId;

    private UUID accountId;

    private BigDecimal amount;

    private String currency;

    private Instant createdAt;

    protected LedgerEntry() {}

    public LedgerEntry(
            UUID transactionId,
            UUID accountId,
            BigDecimal amount,
            String currency
    ) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
