package io.github.krysteq.neobank.auth.exception;

public class UserDidNotExists extends RuntimeException {
    public UserDidNotExists() {
        super("User with id did not exist!");
    }
}
