package io.github.krysteq.neobank;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = "fraud.max-transfers-per-minute=1000")
public abstract class AbstractIntegrationTest {

    @ServiceConnection
    private static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    static {
        postgres.start();
    }


}
