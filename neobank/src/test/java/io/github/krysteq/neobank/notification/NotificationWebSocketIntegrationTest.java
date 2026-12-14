package io.github.krysteq.neobank.notification;

import io.github.krysteq.neobank.AbstractKafkaIntegrationTest;
import io.github.krysteq.neobank.auth.domain.UserRepository;
import io.github.krysteq.neobank.auth.service.JwtService;
import io.github.krysteq.neobank.ledger.LedgerService;
import io.github.krysteq.neobank.transfers.TransferRequest;
import io.github.krysteq.neobank.transfers.TransferService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class NotificationWebSocketIntegrationTest extends AbstractKafkaIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final List<WebSocketSession> openSessions = new ArrayList<>();

    @AfterEach
    void closeSessions() throws IOException {
        for (WebSocketSession session : openSessions) {
            if (session.isOpen()) {
                session.close();
            }
        }
        openSessions.clear();
    }

    @Test
    void receiverGetsNotificationOverWebSocketAfterTransfer() throws Exception {

        initializationDTO sender = initializeUser();
        initializationDTO receiver = initializeUser();
        ledgerService.deposit(sender.userId(), sender.accountId(), new BigDecimal("1000"));

        CollectingHandler inbox = new CollectingHandler();
        connect(inbox, tokenFor(receiver.userId()));

        transferService.transfer(
                sender.userId(),
                new TransferRequest(sender.accountId(), receiver.accountId(), new BigDecimal("100")),
                "ws-transfer-1"
        );

        String json = inbox.messages.poll(20, TimeUnit.SECONDS);

        assertThat(json).isNotNull();
        NotificationResponse notification = objectMapper.readValue(json, NotificationResponse.class);
        assertThat(notification.type()).isEqualTo("TRANSFER");
        assertThat(notification.message()).contains("receive").contains("100");
        assertThat(notification.read()).isFalse();
    }

    @Test
    void senderAndReceiverEachGetTheirOwnNotification() throws Exception {

        initializationDTO sender = initializeUser();
        initializationDTO receiver = initializeUser();
        ledgerService.deposit(sender.userId(), sender.accountId(), new BigDecimal("1000"));

        CollectingHandler senderInbox = new CollectingHandler();
        CollectingHandler receiverInbox = new CollectingHandler();
        connect(senderInbox, tokenFor(sender.userId()));
        connect(receiverInbox, tokenFor(receiver.userId()));

        transferService.transfer(
                sender.userId(),
                new TransferRequest(sender.accountId(), receiver.accountId(), new BigDecimal("100")),
                "ws-transfer-2"
        );

        String senderJson = senderInbox.messages.poll(20, TimeUnit.SECONDS);
        String receiverJson = receiverInbox.messages.poll(20, TimeUnit.SECONDS);

        assertThat(senderJson).isNotNull();
        assertThat(receiverJson).isNotNull();
        assertThat(objectMapper.readValue(senderJson, NotificationResponse.class).message()).contains("send");
        assertThat(objectMapper.readValue(receiverJson, NotificationResponse.class).message()).contains("receive");
    }

    @Test
    void userDoesNotReceiveNotificationsOfOtherUsers() throws Exception {

        initializationDTO sender = initializeUser();
        initializationDTO receiver = initializeUser();
        initializationDTO bystander = initializeUser();
        ledgerService.deposit(sender.userId(), sender.accountId(), new BigDecimal("1000"));

        CollectingHandler receiverInbox = new CollectingHandler();
        CollectingHandler bystanderInbox = new CollectingHandler();
        connect(receiverInbox, tokenFor(receiver.userId()));
        connect(bystanderInbox, tokenFor(bystander.userId()));

        transferService.transfer(
                sender.userId(),
                new TransferRequest(sender.accountId(), receiver.accountId(), new BigDecimal("100")),
                "ws-transfer-3"
        );

        assertThat(receiverInbox.messages.poll(20, TimeUnit.SECONDS)).isNotNull();

        assertThat(bystanderInbox.messages.poll(2, TimeUnit.SECONDS)).isNull();
    }

    @Test
    void connectionWithoutTokenIsRejected() {
        assertThrows(ExecutionException.class, () -> connect(new CollectingHandler(), null));
    }

    @Test
    void connectionWithInvalidTokenIsRejected() {
        assertThrows(ExecutionException.class, () -> connect(new CollectingHandler(), "not-a-valid-token"));
    }

    private String tokenFor(UUID userId) {
        return jwtService.generateToken(userRepository.findById(userId).orElseThrow());
    }

    private WebSocketSession connect(CollectingHandler handler, String token) throws Exception {
        String url = "ws://localhost:" + port + "/ws/notifications" + (token == null ? "" : "?token=" + token);
        WebSocketSession session = new StandardWebSocketClient()
                .execute(handler, url)
                .get(10, TimeUnit.SECONDS);
        openSessions.add(session);
        return session;
    }

    private static class CollectingHandler extends TextWebSocketHandler {

        final BlockingQueue<String> messages = new LinkedBlockingQueue<>();

        @Override
        protected void handleTextMessage(WebSocketSession session, TextMessage message) {
            messages.add(message.getPayload());
        }
    }
}