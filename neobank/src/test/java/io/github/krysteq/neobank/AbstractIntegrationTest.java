package io.github.krysteq.neobank;

import io.github.krysteq.neobank.accounts.AccountResponse;
import io.github.krysteq.neobank.accounts.AccountService;
import io.github.krysteq.neobank.accounts.AddAccountDTO;
import io.github.krysteq.neobank.auth.service.AuthService;
import io.github.krysteq.neobank.auth.web.UserDTO;
import io.github.krysteq.neobank.auth.web.UserResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.GenericContainer;
//import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

@SpringBootTest(
        properties = {
                "fraud.max-transfers-per-minute=1000",
                "outbox.relay.enabled=false",
                "spring.kafka.listener.auto-startup=false"}
)
public abstract class AbstractIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private AccountService accountService;

    @ServiceConnection
    private static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @ServiceConnection(name = "redis")
    private static GenericContainer<?> redis = new GenericContainer<>("redis:7").withExposedPorts(6379);

    //@ServiceConnection
    //private static KafkaContainer kafka = new KafkaContainer("apache/kafka:3.9.0");

    static {
        postgres.start();
        redis.start();
      //  kafka.start();
    }

    public record initializationDTO(UUID userId, UUID accountId) {}

    public initializationDTO initializeUser() {

        UserResponse user = authService.registerNewUser(
                new UserDTO(
                        "Igor Czekierda",
                        UUID.randomUUID() + "@test.pl",
                        "za1xs2cd3"
                ));

        AccountResponse account = accountService.addAccountToLoggedUser(
                user.id(),
                new AddAccountDTO("PLN")
        );

        return new initializationDTO(user.id(), account.id());
    }

}
