package io.github.krysteq.neobank.fraud.web;

import io.github.krysteq.neobank.fraud.FraudRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class FraudExceptionHandler {

    @ExceptionHandler(FraudRejectedException.class)
    public ProblemDetail handleFraudRejectedException(FraudRejectedException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                exception.getMessage()
        );
        problemDetail.setTitle("Transfer rejected!");
        return problemDetail;
    }
}
