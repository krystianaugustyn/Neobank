package io.github.krysteq.neobank.auth;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email
) {
}
