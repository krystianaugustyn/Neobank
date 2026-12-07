package io.github.krysteq.neobank.accounts;

public class CurrencyMismatchException extends RuntimeException {
    public CurrencyMismatchException() {

        super("Wrong match with account currency!");
    }
}
