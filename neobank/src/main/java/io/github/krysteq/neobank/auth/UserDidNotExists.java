package io.github.krysteq.neobank.auth;

public class UserDidNotExists extends RuntimeException {
    public UserDidNotExists() {
        super("User with id did not exist!");
    }
}
