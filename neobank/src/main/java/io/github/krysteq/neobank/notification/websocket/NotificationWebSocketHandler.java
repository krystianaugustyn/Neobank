package io.github.krysteq.neobank.notification.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    private final ConcurrentHashMap<UUID, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {

        UUID userId = (UUID) session.getAttributes().get("userId");

        WebSocketSession safeSession = new ConcurrentWebSocketSessionDecorator(session, 5000, 64 * 1024);

        sessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(safeSession);

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {

        UUID userId = (UUID) session.getAttributes().get("userId");

        Set<WebSocketSession> userSession = sessions.get(userId);

        if (userSession != null) {
            userSession.removeIf(s -> s.getId().equals(session.getId()));
        }
    }

    public void sendToUser(UUID userId, String json) {

        Set<WebSocketSession> userSessions = sessions.get(userId);

        if (userSessions != null) {

            for (WebSocketSession session : userSessions) {

                if (session.isOpen()) {

                    try {
                        session.sendMessage(new TextMessage(json));

                    } catch (Exception e) {
                        log.warn("Message cannot send to the session: {}", session.getId(), e);
                    }

                }

            }

        }

    }

}
