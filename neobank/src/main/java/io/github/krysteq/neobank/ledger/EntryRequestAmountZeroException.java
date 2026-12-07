package io.github.krysteq.neobank.ledger;

public class EntryRequestAmountZeroException extends RuntimeException {
    public EntryRequestAmountZeroException() {

      super("Transaction amount cannot be 0!");
    }
}
