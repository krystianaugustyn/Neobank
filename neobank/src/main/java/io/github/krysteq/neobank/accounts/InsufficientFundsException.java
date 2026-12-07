package io.github.krysteq.neobank.accounts;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException() {

        super("Account 'USER' CANNOT HAVE BALANCE < 0!");
    }
}
