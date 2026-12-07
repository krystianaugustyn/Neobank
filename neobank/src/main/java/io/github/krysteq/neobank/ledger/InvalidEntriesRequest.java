package io.github.krysteq.neobank.ledger;

public class InvalidEntriesRequest extends RuntimeException {
    public InvalidEntriesRequest() {

        super("Entires should count at least 2 or amount sum should be 0!");
    }
}
