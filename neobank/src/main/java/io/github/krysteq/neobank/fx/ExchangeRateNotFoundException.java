package io.github.krysteq.neobank.fx;

public class ExchangeRateNotFoundException extends RuntimeException {
    public ExchangeRateNotFoundException() {

        super("Rate not found!");
    }
}
