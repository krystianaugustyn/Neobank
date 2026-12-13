package io.github.krysteq.neobank;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "fraud.max-transfers-per-minute=1000",
                "outbox.relay.enabled=true",
                "spring.kafka.listener.auto-startup=true"
        }
)
public abstract class AbstractKafkaIntegrationTest extends AbstractIntegrationTest {

    @ServiceConnection
    private static KafkaContainer kafka = new KafkaContainer("apache/kafka:3.8.0");

    static {
        kafka.start();
    }
}