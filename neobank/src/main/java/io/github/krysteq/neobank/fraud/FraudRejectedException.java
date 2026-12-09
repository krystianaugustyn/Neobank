package io.github.krysteq.neobank.fraud;

public class FraudRejectedException extends RuntimeException {
    public FraudRejectedException(String message) {
        super(message);
    }
}
