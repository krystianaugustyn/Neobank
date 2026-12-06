package io.github.krysteq.neobank.auth.web;

public record LoginResponse(
        String token,
        String refreshToken
) {
}
