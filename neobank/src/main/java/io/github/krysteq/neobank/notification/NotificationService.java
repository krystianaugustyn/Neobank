package io.github.krysteq.neobank.notification;

import io.github.krysteq.neobank.common.PageResponse;
import io.github.krysteq.neobank.common.events.TransferCompletedEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository
    ) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void handleTransferCompleted(UUID eventId, TransferCompletedEvent event) {

        if (!notificationRepository.existsByEventIdAndUserId(eventId, event.receiverUserId())) {

            notificationRepository.save(
                    new Notification(
                            event.receiverUserId(),
                            eventId,
                            "TRANSFER",
                            "You receive transfer for amount: " + event.amount() + " " + event.currency()
                    )
            );

        }


        if (!notificationRepository.existsByEventIdAndUserId(eventId, event.senderUserId())) {

            notificationRepository.save(
                    new Notification(
                            event.senderUserId(),
                            eventId,
                            "TRANSFER",
                            "You send transfer for amount: " + event.amount() + " " + event.currency()
                    )
            );

        }

    }

    @Transactional
    public void markAsRead(UUID userId, UUID notificationId) {
        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));
        notification.markAsRead();
    }

    public PageResponse<NotificationResponse> getNotifications(UUID userId, int page, int size) {

        size = Math.min(100, Math.max(1, size));
        page = Math.max(0, page);

        Page<Notification> results = notificationRepository.
                findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));

        List<NotificationResponse> items = results.getContent().stream()
                .map(notification -> new NotificationResponse(
                        notification.getId(),
                        notification.getType(),
                        notification.getMessage(),
                        notification.getRead(),
                        notification.getCreatedAt()
                )).toList();

        return new PageResponse<>(items, page, size, results.getTotalElements());
    }
}
