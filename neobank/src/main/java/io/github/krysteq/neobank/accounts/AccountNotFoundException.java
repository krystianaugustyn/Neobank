package io.github.krysteq.neobank.accounts;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException() {

        super("Account did not exists or user did not have this account!");
    }
}
