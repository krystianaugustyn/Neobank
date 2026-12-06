package io.github.krysteq.neobank.auth.web;

import io.github.krysteq.neobank.auth.exception.EmailAlreadyExist;
import io.github.krysteq.neobank.auth.exception.InvalidCredentialsException;
import io.github.krysteq.neobank.auth.exception.InvalidRefreshTokenException;
import io.github.krysteq.neobank.auth.exception.UserDidNotExists;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
        problemDetail.setTitle("User did not exist!");
        return problemDetail;
    }

    @ExceptionHandler(UserDidNotExists.class)
    public ProblemDetail handleUserDidNotExists(InvalidCredentialsException exception) {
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

}
