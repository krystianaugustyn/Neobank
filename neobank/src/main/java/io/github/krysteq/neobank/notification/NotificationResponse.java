package io.github.krysteq.neobank.notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String type,
        String message,
        boolean read,
        Instant createdAt
) {
}
