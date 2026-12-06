package io.github.krysteq.neobank.auth.exception;

public class EmailAlreadyExist extends RuntimeException {

    public EmailAlreadyExist(String email) {
        super("Email " + email + " already exist!");
    }
}
