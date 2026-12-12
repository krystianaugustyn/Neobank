package io.github.krysteq.neobank.notification;

import java.util.UUID;

public record NotificationCreatedEvent(
        UUID userId,
        NotificationResponse notification
) {
}
