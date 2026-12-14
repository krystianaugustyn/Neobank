package io.github.krysteq.neobank.auth.web;

import io.github.krysteq.neobank.auth.JwtResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @GetMapping(path="/api/me")
    public JwtResponse getAuthoritiesAndSub(Authentication authentication) {
        String id = authentication.getName();

        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(auth -> auth.getAuthority())
                .orElse("UNKNOWN");

        return new JwtResponse(id, role);
    }
}
