package io.github.krysteq.neobank.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
            ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerNewUser(UserDTO userData) {

        User user = new User(
                userData.fullName(),
                userData.email(),
                passwordEncoder.encode(userData.password()),
                UserRoles.USER,
                Instant.now()
        );

        userRepository.save(user);
    }
}
