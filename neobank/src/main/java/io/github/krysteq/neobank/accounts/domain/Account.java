package io.github.krysteq.neobank.accounts.domain;

import io.github.krysteq.neobank.accounts.AccountType;
import io.github.krysteq.neobank.accounts.InsufficientFundsException;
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

    public BigDecimal applyDelta(BigDecimal delta) {
        BigDecimal newBalance = balance.add(delta);

        if (type == AccountType.USER && newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException();
        }

        this.balance = newBalance;
        return balance;
    }

    public AccountType getType() {
        return type;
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

    public UUID getUserId() {
        return userId;
    }
}
