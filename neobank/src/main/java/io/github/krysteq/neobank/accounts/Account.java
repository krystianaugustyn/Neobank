package io.github.krysteq.neobank.accounts;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="accounts")
public class Account {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID userId;

    @Enumerated(EnumType.STRING)
    private AccountType type;

    private String currency;

    private BigDecimal balance;

    private Instant createdAt;

    protected Account() {}

    public Account(
            UUID userId,
            String currency
    ) {
        this.userId = userId;
        this.type = AccountType.USER;
        this.currency = currency;
        this.balance = BigDecimal.ZERO;
        this.createdAt = Instant.now();
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public UUID getId() {
        return id;
    }

    public AccountType getType() {
        return type;
    }
}
