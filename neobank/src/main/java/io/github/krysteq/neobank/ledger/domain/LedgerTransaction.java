package io.github.krysteq.neobank.ledger.domain;

import io.github.krysteq.neobank.ledger.TransactionType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="ledger_transactions")
public class LedgerTransaction {

    @Id
    @GeneratedValue
    private UUID id;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    private Instant createdAt;

    protected LedgerTransaction() {}

    public LedgerTransaction(
            TransactionType type
    ) {
        this.type = type;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }
}
