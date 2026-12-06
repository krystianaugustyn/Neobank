package io.github.krysteq.neobank.accounts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddAccountDTO(

        @NotBlank @Pattern(regexp = "[A-Z]{3}")
        String currency

) {
}
