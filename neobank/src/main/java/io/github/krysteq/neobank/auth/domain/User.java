package io.github.krysteq.neobank.auth.domain;

import io.github.krysteq.neobank.auth.UserRoles;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue
    private UUID id;

    private String fullName;

    private String email;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private UserRoles role;

    private Instant createdAt;

    protected User() {}

    public User(
            String fullName,
            String email,
            String passwordHash,
            UserRoles role,
            Instant createdAt
    ) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = createdAt;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UUID getId() {
        return id;
    }

    public void setPassword(String newPassword) {
        this.passwordHash = newPassword;
    }

    public String getHashedPassword() {
        return passwordHash;
    }

    public UserRoles getRole() {
        return role;
    }

    public void setRole(UserRoles newRole) {
        this.role = newRole;
    }

}
