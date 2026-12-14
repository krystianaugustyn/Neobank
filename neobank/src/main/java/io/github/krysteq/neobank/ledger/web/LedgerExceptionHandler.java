package io.github.krysteq.neobank.ledger.web;

import io.github.krysteq.neobank.ledger.EntryRequestAmountZeroException;
import io.github.krysteq.neobank.ledger.InvalidEntriesRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class LedgerExceptionHandler {

    @ExceptionHandler(EntryRequestAmountZeroException.class)
    public ProblemDetail handleEntryRequestAmountZeroException(EntryRequestAmountZeroException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                exception.getMessage()
        );
        problemDetail.setTitle("Transaction amount cannot be 0!");
        return problemDetail;
    }

    @ExceptionHandler(InvalidEntriesRequest.class)
    public ProblemDetail handleInvalidEntriesRequest(InvalidEntriesRequest exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                exception.getMessage()
        );
        problemDetail.setTitle("Invalid Entry request!");
        return problemDetail;
    }
}
