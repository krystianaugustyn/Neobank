package io.github.krysteq.neobank.fx.web;

import io.github.krysteq.neobank.fx.ExchangeAmountTooSmallException;
import io.github.krysteq.neobank.fx.ExchangeRateNotFoundException;
import io.github.krysteq.neobank.fx.SameCurrencyExchangeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class FxExceptionHandler {

    @ExceptionHandler(ExchangeAmountTooSmallException.class)
    public ProblemDetail handleExchangeAmountTooSmallException(ExchangeAmountTooSmallException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
        problemDetail.setTitle("Amount too small!");
        return problemDetail;
    }

    @ExceptionHandler(ExchangeRateNotFoundException.class)
    public ProblemDetail handleExchangeRateNotFoundException(ExchangeRateNotFoundException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
        problemDetail.setTitle("Rate not found!");
        return problemDetail;
    }

    @ExceptionHandler(SameCurrencyExchangeException.class)
    public ProblemDetail handleSameCurrencyExchangeException(SameCurrencyExchangeException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
        problemDetail.setTitle("Same currency exchange!");
        return problemDetail;
    }
}
