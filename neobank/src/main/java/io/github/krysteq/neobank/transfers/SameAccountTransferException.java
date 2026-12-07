package io.github.krysteq.neobank.transfers;

public class SameAccountTransferException extends RuntimeException {
    public SameAccountTransferException() {

        super("It is not allowed to send money to the same account!");
    }
}
