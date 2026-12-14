package io.github.krysteq.neobank.auth;

public record JwtResponse(
        String id,
        String role
) {
}
