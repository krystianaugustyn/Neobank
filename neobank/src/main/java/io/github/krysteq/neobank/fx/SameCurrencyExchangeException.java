package io.github.krysteq.neobank.fx;

public class SameCurrencyExchangeException extends RuntimeException {
    public SameCurrencyExchangeException() {

        super("You have to have different currency to exchange currency!");
    }
}
