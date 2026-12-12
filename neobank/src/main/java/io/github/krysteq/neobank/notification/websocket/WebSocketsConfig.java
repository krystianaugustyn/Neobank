package io.github.krysteq.neobank.notification.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketsConfig implements WebSocketConfigurer {

    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;

    private final NotificationWebSocketHandler notificationWebSocketHandler;

    public WebSocketsConfig(
            JwtHandshakeInterceptor jwtHandshakeInterceptor,
            NotificationWebSocketHandler notificationWebSocketHandler
    ) {
        this.jwtHandshakeInterceptor = jwtHandshakeInterceptor;
        this.notificationWebSocketHandler = notificationWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(
                notificationWebSocketHandler,
                "/ws/notifications")
                .addInterceptors(jwtHandshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }
}
