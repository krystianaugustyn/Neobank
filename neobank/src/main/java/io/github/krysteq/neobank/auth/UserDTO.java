package io.github.krysteq.neobank.auth;

public record UserDTO(
        String fullName,
        String email,
        String password
) {
}
