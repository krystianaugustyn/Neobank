package io.github.krysteq.neobank.notification.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="notifications")
public class Notification {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID userId;

    private UUID eventId;

    private String type;

    private String message;

    private boolean isRead;

    private Instant createdAt;

    protected Notification() {}

    public Notification(
            UUID userId,
            UUID eventId,
            String type,
            String message
    ) {
        this.userId = userId;
        this.eventId = eventId;
        this.type = type;
        this.message = message;
        this.isRead = false;
        this.createdAt = Instant.now();
    }

    public void markAsRead() {
        isRead = true;
    }

    public UUID getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public boolean getRead() {
        return isRead;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
