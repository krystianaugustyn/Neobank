package io.github.krysteq.neobank.transfers;

public class IdempotencyKeyReusedException extends RuntimeException {
    public IdempotencyKeyReusedException() {

        super("Idempotency key is already used to other transfer!");
    }
}
