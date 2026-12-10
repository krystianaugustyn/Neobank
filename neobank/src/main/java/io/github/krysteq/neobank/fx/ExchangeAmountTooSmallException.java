package io.github.krysteq.neobank.fx;

public class ExchangeAmountTooSmallException extends RuntimeException {
    public ExchangeAmountTooSmallException() {

        super("Amount too small!");
    }
}
