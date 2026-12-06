package io.github.krysteq.neobank.auth.service;

import io.github.krysteq.neobank.auth.domain.*;
import io.github.krysteq.neobank.auth.exception.EmailAlreadyExist;
import io.github.krysteq.neobank.auth.exception.InvalidCredentialsException;
import io.github.krysteq.neobank.auth.exception.InvalidRefreshTokenException;
import io.github.krysteq.neobank.auth.exception.UserDidNotExists;
import io.github.krysteq.neobank.auth.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static io.github.krysteq.neobank.auth.service.RefreshTokenService.hash;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    private final RefreshTokenRepository refreshTokenRepository;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            RefreshTokenRepository refreshTokenRepository
            ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public UserResponse registerNewUser(UserDTO userData) {

        if (userRepository.existsByEmail(userData.email())) {
            throw new EmailAlreadyExist(userData.email());
        }

        User user = new User(
                userData.fullName(),
                userData.email(),
                passwordEncoder.encode(userData.password()),
                UserRoles.USER,
                Instant.now()
        );

        User newUser = userRepository.save(user);

        return new UserResponse(newUser.getId(), newUser.getFullName(), newUser.getEmail());
    }

    public LoginResponse loginUser(LoginRequest loginData) {

        User loggedUser = userRepository.findByEmail(loginData.email())
                .orElseThrow(() -> new InvalidCredentialsException());

        if (!passwordEncoder.matches(loginData.password(), loggedUser.getHashedPassword())) {
            throw new InvalidCredentialsException();
        }

        return new LoginResponse(jwtService.generateToken(loggedUser), refreshTokenService.createRefreshToken(loggedUser.getId()));

    }

    @Transactional
    public LoginResponse refreshToken(RefreshRequest refreshRequest) {
        String refreshTokenHash = hash(refreshRequest.refreshToken());

        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(refreshTokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException());

        if (refreshToken.getRevoked() || refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException();
        }

        refreshToken.setRevoked();

        UUID userId = refreshToken.getUserId();
        User loggedUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserDidNotExists());

        return new LoginResponse(jwtService.generateToken(loggedUser), refreshTokenService.createRefreshToken(userId));

    }

    @Transactional
    public void logout(RefreshRequest refreshRequest) {
        String refreshTokenHash = hash(refreshRequest.refreshToken());

        refreshTokenRepository.findByTokenHash(refreshTokenHash)
                .ifPresent(token -> {
                    token.setRevoked();
                    refreshTokenRepository.save(token);
                });



    }
}
