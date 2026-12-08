package io.github.krysteq.neobank.ledger;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record EntryResponse(
        UUID id,
        UUID transactionId,
        BigDecimal amount,
        String currency,
        Instant createdAt
) {
}
