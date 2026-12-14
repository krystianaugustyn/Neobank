package io.github.krysteq.neobank.notification.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    boolean existsByEventIdAndUserId(UUID eventId, UUID userId);

    Optional<Notification> findByIdAndUserId(UUID id, UUID userId);
}
