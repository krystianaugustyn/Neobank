package io.github.krysteq.neobank.auth;

public record LoginResponse(
        String token,
        String refreshToken
) {
}
