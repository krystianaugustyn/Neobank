package io.github.krysteq.neobank.notification;

import io.github.krysteq.neobank.AbstractIntegrationTest;
import io.github.krysteq.neobank.common.events.TransferCompletedEvent;
import io.github.krysteq.neobank.ledger.LedgerService;
import io.github.krysteq.neobank.transfers.TransferRequest;
import io.github.krysteq.neobank.transfers.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.kafka.KafkaContainer;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.assertj.core.api.Assertions.assertThat;

@TestPropertySource(properties = {"outbox.relay.enabled=true", "spring.kafka.listener.auto-startup=true"})
public class NotificationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationService notificationService;

    @ServiceConnection
    private static KafkaContainer kafka = new KafkaContainer("apache/kafka:3.8.0");

    static {
        kafka.start();
    }

    @Test
    void transferCreatesNotificationsForBothUsers() {

        initializationDTO user1 = initializeUser();
        initializationDTO user2 = initializeUser();

        ledgerService.deposit(user1.userId(), user1.accountId(), new BigDecimal("1000"));

        transferService.transfer(
                user1.userId(),
                new TransferRequest(user1.accountId(), user2.accountId(), new BigDecimal("100")),
                "przelew-1"
        );

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertEquals(1, notificationRepository
                        .findByUserIdOrderByCreatedAtDesc(user2.userId(), PageRequest.of(0, 10)).getTotalElements()));

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertEquals(1, notificationRepository
                        .findByUserIdOrderByCreatedAtDesc(user1.userId(), PageRequest.of(0, 10)).getTotalElements()));
    }

    @Test
    void checkIfIdempotencyOfTransferIsCorrect() {

        initializationDTO user1 = initializeUser();
        initializationDTO user2 = initializeUser();

        ledgerService.deposit(user1.userId(), user1.accountId(), new BigDecimal("1000"));

        transferService.transfer(
                user1.userId(),
                new TransferRequest(user1.accountId(), user2.accountId(), new BigDecimal("100")),
                "przelew-1"
        );

        transferService.transfer(
                user1.userId(),
                new TransferRequest(user1.accountId(), user2.accountId(), new BigDecimal("100")),
                "przelew-1"
        );

        await().during(Duration.ofSeconds(3)).atMost(Duration.ofSeconds(25)).untilAsserted(() ->
                assertEquals(1, notificationRepository
                        .findByUserIdOrderByCreatedAtDesc(user2.userId(), PageRequest.of(0, 10)).getTotalElements()));

        await().during(Duration.ofSeconds(3)).atMost(Duration.ofSeconds(25)).untilAsserted(() ->
                assertEquals(1, notificationRepository
                        .findByUserIdOrderByCreatedAtDesc(user1.userId(), PageRequest.of(0, 10)).getTotalElements()));

    }

    @Test
    void handleTransferCompletedIgnoresDuplicateEvent() {

        initializationDTO user1 = initializeUser();
        initializationDTO user2 = initializeUser();

        UUID eventId = UUID.randomUUID();
        TransferCompletedEvent event = new TransferCompletedEvent(
                UUID.randomUUID(), user1.userId(), user2.userId(),
                user1.accountId(), user2.accountId(),
                new BigDecimal("100"), "PLN", Instant.now());

        notificationService.handleTransferCompleted(eventId, event);
        notificationService.handleTransferCompleted(eventId, event);

        Page<Notification> senderNotifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(user1.userId(), PageRequest.of(0, 10));
        Page<Notification> recipientNotifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(user2.userId(), PageRequest.of(0, 10));

        assertThat(senderNotifications.getTotalElements()).isEqualTo(1);
        assertThat(recipientNotifications.getTotalElements()).isEqualTo(1);
    }

}
