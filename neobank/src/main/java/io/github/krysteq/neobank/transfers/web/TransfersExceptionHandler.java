package io.github.krysteq.neobank.transfers.web;

import io.github.krysteq.neobank.transfers.IdempotencyKeyReusedException;
import io.github.krysteq.neobank.transfers.SameAccountTransferException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TransfersExceptionHandler {

    @ExceptionHandler(SameAccountTransferException.class)
    public ProblemDetail handleSameAccountTransferException(SameAccountTransferException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
        problemDetail.setTitle("Same accounts to send money!");
        return problemDetail;
    }

    @ExceptionHandler(IdempotencyKeyReusedException.class)
    public ProblemDetail handleIdempotencyKeyReusedException(IdempotencyKeyReusedException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
        problemDetail.setTitle("Idempotency key is already used!");
        return problemDetail;
    }
}
