package io.github.krysteq.neobank.notification;

import io.github.krysteq.neobank.notification.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

@Component
public class NotificationPushListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationPushListener.class);

    private final NotificationWebSocketHandler notificationWebSocketHandler;

    private final ObjectMapper objectMapper;

    public NotificationPushListener(
            NotificationWebSocketHandler notificationWebSocketHandler,
            ObjectMapper objectMapper
    ) {
        this.notificationWebSocketHandler = notificationWebSocketHandler;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotificationCreated(NotificationCreatedEvent event) {

        try {
            String json = objectMapper.writeValueAsString(event.notification());
            notificationWebSocketHandler.sendToUser(event.userId(), json);
        } catch (Exception e) {
            log.warn("Cannot push notification to user {}", event.userId(), e);
        }
    }


}
