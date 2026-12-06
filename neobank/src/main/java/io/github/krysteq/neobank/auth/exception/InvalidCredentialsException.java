package io.github.krysteq.neobank.auth.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Wrong email or password!");
    }
}
