package io.github.krysteq.neobank.notification;

import io.github.krysteq.neobank.common.events.TransferCompletedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class NotificationConsumer {

    private final ObjectMapper objectMapper;

    private final NotificationService notificationService;

    public NotificationConsumer(
            ObjectMapper objectMapper,
            NotificationService notificationService
    ) {
       this.objectMapper = objectMapper;
       this.notificationService = notificationService;
    }

    @KafkaListener(topics = "transfer-events")
    public void onTransferEvent(
            String payload,
            @Header("eventId") byte[] eventIdHeader
    ) {
        UUID eventId = UUID.fromString(new String(eventIdHeader, StandardCharsets.UTF_8));
        TransferCompletedEvent event = objectMapper.readValue(payload, TransferCompletedEvent.class);
        notificationService.handleTransferCompleted(eventId, event);
    }
}
