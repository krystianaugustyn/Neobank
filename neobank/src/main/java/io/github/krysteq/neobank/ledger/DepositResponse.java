package io.github.krysteq.neobank.ledger;

import java.util.UUID;

public record DepositResponse (
        UUID transactionId
) {
}
