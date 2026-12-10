package io.github.krysteq.neobank.fx;

import java.math.BigDecimal;

public record ExchangeResponse(

        BigDecimal fromAmount,

        String fromCurrency,

        BigDecimal toAmount,

        String toCurrency,

        BigDecimal rate

) {
}
