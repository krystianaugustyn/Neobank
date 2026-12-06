package io.github.krysteq.neobank.auth.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserDTO(
        @NotBlank
        String fullName,

        @NotBlank @Email
        String email,

        @NotBlank @Size(min=8, max=72)
        String password
) {
}
