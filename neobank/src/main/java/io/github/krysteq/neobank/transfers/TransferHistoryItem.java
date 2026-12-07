package io.github.krysteq.neobank.transfers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferHistoryItem(
        UUID id,
        UUID fromAccountId,
        UUID toAccountId,
        BigDecimal amount,
        String currency,
        TransferStatus status,
        Instant createdAt,
        TransferDirection direction
) {
}
