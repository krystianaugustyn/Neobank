package io.github.krysteq.neobank.auth;

public class EmailAlreadyExist extends RuntimeException {

    public EmailAlreadyExist(String email) {
        super("Email " + email + " already exist!");
    }
}
