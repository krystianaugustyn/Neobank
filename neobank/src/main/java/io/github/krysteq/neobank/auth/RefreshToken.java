package io.github.krysteq.neobank.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID userId;

    private String tokenHash;

    private Instant expiresAt;

    private boolean revoked;

    private Instant createdAt;


    public RefreshToken() {}

    public RefreshToken(
            UUID id,
            UUID userId,
            String tokenHash,
            Instant expiresAt
    ) {
        this.id = id;
        this.userId = userId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.revoked = false;
        this.createdAt = Instant.now();
    }
}
