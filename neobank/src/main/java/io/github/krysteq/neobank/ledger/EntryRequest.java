package io.github.krysteq.neobank.ledger;

import java.math.BigDecimal;
import java.util.UUID;

public record EntryRequest(
        UUID accountId,
        BigDecimal amount,
        String currency
) {
}
