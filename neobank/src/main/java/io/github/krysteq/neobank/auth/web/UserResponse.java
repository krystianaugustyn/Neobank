package io.github.krysteq.neobank.auth.web;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email
) {
}
