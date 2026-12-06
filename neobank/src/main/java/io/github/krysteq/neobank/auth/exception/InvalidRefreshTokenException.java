package io.github.krysteq.neobank.auth.exception;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException() {
        super("Refresh token with hash did not exist!");
    }
}
