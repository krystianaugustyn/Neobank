package io.github.krysteq.neobank.accounts;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(

        UUID id,

        BigDecimal balance,

        String currency
) {
}
