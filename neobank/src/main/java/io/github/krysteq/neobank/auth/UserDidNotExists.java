package io.github.krysteq.neobank.auth;

import java.util.UUID;

public class UserDidNotExists extends RuntimeException {
    public UserDidNotExists() {
        super("User with id did not exist!");
    }
}
