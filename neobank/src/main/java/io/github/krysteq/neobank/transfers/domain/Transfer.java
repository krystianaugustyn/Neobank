package io.github.krysteq.neobank.transfers.domain;

import io.github.krysteq.neobank.transfers.TransferStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="transfers")
public class Transfer {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID fromAccountId;

    private UUID toAccountId;

    private BigDecimal amount;

    private String currency;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    private UUID ledgerTransactionId;

    private Instant createdAt;

    private UUID userId;

    private String idempotencyKey;

    protected Transfer() {}

    public Transfer(
            UUID fromAccountId,
            UUID toAccountId,
            BigDecimal amount,
            String currency,
            TransferStatus status,
            UUID ledgerTransactionId,
            UUID userId,
            String idempotencyKey
    ) {
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.ledgerTransactionId = ledgerTransactionId;
        this.createdAt = Instant.now();
        this.userId = userId;
        this.idempotencyKey = idempotencyKey;
    }

    public UUID getId() {
        return id;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public UUID getFromAccountId() {
        return fromAccountId;
    }

    public UUID getToAccountId() {
        return toAccountId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

}
