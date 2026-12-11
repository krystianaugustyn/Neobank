package io.github.krysteq.neobank.notification;

import io.github.krysteq.neobank.common.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;
    }

    @GetMapping(path="/api/notifications")
    public PageResponse<NotificationResponse> getNotifications(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID userId = UUID.fromString(authentication.getName());

        return notificationService.getNotifications(userId, page, size);
    }

    @PostMapping("/api/notifications/{id}/read")
    public ResponseEntity<Void> markAsRead(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = UUID.fromString(authentication.getName());
        notificationService.markAsRead(userId, id);
        return ResponseEntity.noContent().build();
    }
}

