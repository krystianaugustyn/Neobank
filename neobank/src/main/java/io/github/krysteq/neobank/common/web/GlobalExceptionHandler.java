package io.github.krysteq.neobank.common.web;

import io.github.krysteq.neobank.accounts.AccountNotFoundException;
import io.github.krysteq.neobank.accounts.CurrencyMismatchException;
import io.github.krysteq.neobank.accounts.InsufficientFundsException;
import io.github.krysteq.neobank.auth.exception.EmailAlreadyExist;
import io.github.krysteq.neobank.auth.exception.InvalidCredentialsException;
import io.github.krysteq.neobank.auth.exception.InvalidRefreshTokenException;
import io.github.krysteq.neobank.auth.exception.UserDidNotExists;
import io.github.krysteq.neobank.fraud.FraudRejectedException;
import io.github.krysteq.neobank.fx.ExchangeAmountTooSmallException;
import io.github.krysteq.neobank.fx.ExchangeRateNotFoundException;
import io.github.krysteq.neobank.fx.SameCurrencyExchangeException;
import io.github.krysteq.neobank.ledger.EntryRequestAmountZeroException;
import io.github.krysteq.neobank.ledger.InvalidEntriesRequest;
import io.github.krysteq.neobank.notification.NotificationNotFoundException;
import io.github.krysteq.neobank.transfers.IdempotencyKeyReusedException;
import io.github.krysteq.neobank.transfers.SameAccountTransferException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyExist.class)
    public ProblemDetail handleEmailAlreadyExists(EmailAlreadyExist exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
        problemDetail.setTitle("Email already Exists!");
        return problemDetail;
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentialsException(InvalidCredentialsException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );
        problemDetail.setTitle("Invalid credentials");
        return problemDetail;
    }

    @ExceptionHandler(UserDidNotExists.class)
    public ProblemDetail handleUserDidNotExists(UserDidNotExists exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );
        problemDetail.setTitle("User with id not found!");
        return problemDetail;
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ProblemDetail handleInvalidRefreshTokenException(InvalidRefreshTokenException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );
        problemDetail.setTitle("Invalid refresh token!");
        return problemDetail;
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ProblemDetail handleInsufficientFundsException(InsufficientFundsException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
        problemDetail.setTitle("User cannot have balance < 0!");
        return problemDetail;
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ProblemDetail handleAccountNotFoundException(AccountNotFoundException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
        problemDetail.setTitle("Account did not exists or user did not have this account!");
        return problemDetail;
    }

    @ExceptionHandler(CurrencyMismatchException.class)
    public ProblemDetail handleCurrencyMismatchException(CurrencyMismatchException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
        problemDetail.setTitle("Wrong amtch with account currency!");
        return problemDetail;
    }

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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Request conflicts with another one in progress, please retry."
        );
        problemDetail.setTitle("Conflict");
        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more fields are invalid."
        );
        problemDetail.setTitle("Validation failed!");
        problemDetail.setProperty("errors", errors);
        return problemDetail;
    }

    @ExceptionHandler(FraudRejectedException.class)
    public ProblemDetail handleFraudRejectedException(FraudRejectedException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                exception.getMessage()
        );
        problemDetail.setTitle("Transfer rejected!");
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

    @ExceptionHandler(ExchangeAmountTooSmallException.class)
    public ProblemDetail handleExchangeAmountTooSmallException(ExchangeAmountTooSmallException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
        problemDetail.setTitle("Amount too small!");
        return problemDetail;
    }

    @ExceptionHandler(NotificationNotFoundException.class)
    public ProblemDetail handleNotificationNotFound(NotificationNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Notification not found");
        return pd;
    }
}
