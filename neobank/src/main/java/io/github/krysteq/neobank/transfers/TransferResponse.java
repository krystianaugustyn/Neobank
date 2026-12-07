package io.github.krysteq.neobank.transfers;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferResponse(
        UUID transferId,
        TransferStatus transferStatus,
        BigDecimal amount,
        String currency
) {
}
