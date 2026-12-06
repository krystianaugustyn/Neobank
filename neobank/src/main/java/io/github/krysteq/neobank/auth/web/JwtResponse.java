package io.github.krysteq.neobank.auth.web;

public record JwtResponse(
        String id,
        String role
) {
}
