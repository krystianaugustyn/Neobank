package io.github.krysteq.neobank.auth.web;

import io.github.krysteq.neobank.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<UserResponse> registerNewUser(@Valid @RequestBody UserDTO userData) {
        UserResponse response = authService.registerNewUser(userData);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(path="/api/auth/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest loginData) {
        LoginResponse response = authService.loginUser(loginData);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping(path="/api/auth/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@Valid @RequestBody RefreshRequest refreshRequest) {
        LoginResponse response = authService.refreshToken(refreshRequest);

        return ResponseEntity.status(HttpStatus.OK).body((response));
    }

    @PostMapping(path="/api/auth/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest refreshRequest) {
        authService.logout(refreshRequest);

        return ResponseEntity.noContent().build();
    }
}
