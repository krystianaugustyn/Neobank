package io.github.krysteq.neobank.auth;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(path="/api/auth/register")
    public void registerNewUser(@RequestBody UserDTO userData) {
        authService.registerNewUser(userData);
    }
}
