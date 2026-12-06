package io.github.krysteq.neobank.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService
            ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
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
}
