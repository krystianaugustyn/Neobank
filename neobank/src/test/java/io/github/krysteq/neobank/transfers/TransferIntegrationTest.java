package io.github.krysteq.neobank.transfers;

import io.github.krysteq.neobank.AbstractIntegrationTest;
import io.github.krysteq.neobank.accounts.*;
import io.github.krysteq.neobank.auth.service.AuthService;
import io.github.krysteq.neobank.auth.web.UserDTO;
import io.github.krysteq.neobank.auth.web.UserResponse;
import io.github.krysteq.neobank.ledger.LedgerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TransferIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private JdbcTemplate jdbc;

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

    @Test
    void checkIfTransferBetweenTwoAccountsIsCorrectly() {

        initializationDTO user1 = initializeUser();
        initializationDTO user2 = initializeUser();

        ledgerService.deposit(user1.userId, user1.accountId, new BigDecimal("100"));

        transferService.transfer(
                user1.userId,
                new TransferRequest(user1.accountId, user2.accountId, new BigDecimal("30")),
                "przelew-1"
        );

        BigDecimal balanceUser1 = accountService.getOwnedAccount(user1.userId, user1.accountId).balance();
        BigDecimal balanceUser2 = accountService.getOwnedAccount(user2.userId, user2.accountId).balance();

        assertEquals(0, new BigDecimal("70.00").compareTo(balanceUser1));
        assertEquals(0, new BigDecimal("30.00").compareTo(balanceUser2));

        BigDecimal totalSum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(balance), 0) FROM accounts",
                BigDecimal.class
        );

        assertEquals(0, BigDecimal.ZERO.compareTo(totalSum));
    }

    @Test
    void checkIfItsPossibleToTransferNotEnoughAmountOfMoney() {

        initializationDTO user1 = initializeUser();
        initializationDTO user2 = initializeUser();

        ledgerService.deposit(user1.userId, user1.accountId, new BigDecimal("100"));
        assertThrows(InsufficientFundsException.class, () ->
                transferService.transfer(
                        user1.userId,
                        new TransferRequest(user1.accountId, user2.accountId, new BigDecimal("500")),
                        "przelew-1"
                )
        );

        BigDecimal balanceUser1 = accountService.getOwnedAccount(user1.userId, user1.accountId).balance();
        BigDecimal balanceUser2 = accountService.getOwnedAccount(user2.userId, user2.accountId).balance();

        assertEquals(0, new BigDecimal("100.00").compareTo(balanceUser1));
        assertEquals(0, new BigDecimal("0.00").compareTo(balanceUser2));
    }

    @Test
    void checkIfImpotenceKeyIdeaIsCorrectly() {

        initializationDTO user1 = initializeUser();
        initializationDTO user2 = initializeUser();

        ledgerService.deposit(user1.userId, user1.accountId, new BigDecimal("100"));

        TransferResponse response1 = transferService.transfer(
                user1.userId,
                new TransferRequest(user1.accountId, user2.accountId, new BigDecimal("30")),
                "przelew-1"
        );

        TransferResponse response2 = transferService.transfer(
                user1.userId,
                new TransferRequest(user1.accountId, user2.accountId, new BigDecimal("30")),
                "przelew-1"
        );

        assertEquals(response1.transferId(), response2.transferId());

        BigDecimal balanceUser1 = accountService.getOwnedAccount(user1.userId, user1.accountId).balance();
        BigDecimal balanceUser2 = accountService.getOwnedAccount(user2.userId, user2.accountId).balance();

        assertEquals(0, new BigDecimal("70.00").compareTo(balanceUser1));
        assertEquals(0, new BigDecimal("30.00").compareTo(balanceUser2));

    }

    @Test
    void concurrentTransfersNeverOverdrawAccount() throws Exception {

        initializationDTO user1 = initializeUser();
        initializationDTO user2 = initializeUser();

        ledgerService.deposit(user1.userId, user1.accountId, new BigDecimal("50"));

        int threads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger unsuccess = new AtomicInteger();
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Object>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            String idempotencyKey = "thread-" + i;

            futures.add(executor.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    transferService.transfer(
                            user1.userId,
                            new TransferRequest(user1.accountId, user2.accountId, new BigDecimal("10")),
                            idempotencyKey
                    );
                    success.getAndIncrement();
                } catch (InsufficientFundsException e) {
                    unsuccess.getAndIncrement();
                }

                return null;
            }));
        }

        ready.await();
        start.countDown();
        for (Future<Object> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        executor.shutdown();

        assertEquals(5, success.get());
        assertEquals(5, unsuccess.get());

        BigDecimal balanceUser1 = accountService.getOwnedAccount(user1.userId(), user1.accountId()).balance();
        BigDecimal balanceUser2 = accountService.getOwnedAccount(user2.userId(), user2.accountId()).balance();

        assertEquals(0, BigDecimal.ZERO.compareTo(balanceUser1));
        assertEquals(0, new BigDecimal("50").compareTo(balanceUser2));

        BigDecimal totalSum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(balance), 0) FROM accounts", BigDecimal.class);
        assertEquals(0, BigDecimal.ZERO.compareTo(totalSum));

    }

    @Test
    void concurrentTransfersInBothDirectionsShouldAvoidDeadlock() throws Exception {

        initializationDTO user1 = initializeUser();
        initializationDTO user2 = initializeUser();

        ledgerService.deposit(user1.userId(), user1.accountId(), new BigDecimal("1000"));
        ledgerService.deposit(user2.userId(), user2.accountId(), new BigDecimal("1000"));

        int threads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger unsuccess = new AtomicInteger();
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Object>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            String idempotencyKey = "thread-" + i;

            boolean forward = i % 2 == 0;
            initializationDTO from = forward ? user1 : user2;
            initializationDTO to = forward ? user2 : user1;

            futures.add(executor.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    transferService.transfer(
                            from.userId(),
                            new TransferRequest(from.accountId(), to.accountId(), new BigDecimal("10")),
                            idempotencyKey
                    );
                    success.getAndIncrement();
                } catch (InsufficientFundsException e) {
                    unsuccess.getAndIncrement();
                }
                return null;
            }));
        }

        ready.await();
        start.countDown();
        for (Future<Object> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        executor.shutdown();

        assertEquals(10, success.get());
        assertEquals(0, unsuccess.get());

        BigDecimal balanceUser1 = accountService.getOwnedAccount(user1.userId(), user1.accountId()).balance();
        BigDecimal balanceUser2 = accountService.getOwnedAccount(user2.userId(), user2.accountId()).balance();

        assertEquals(0, new BigDecimal("1000").compareTo(balanceUser1));
        assertEquals(0, new BigDecimal("1000").compareTo(balanceUser2));

        BigDecimal totalSum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(balance), 0) FROM accounts", BigDecimal.class);
        assertEquals(0, BigDecimal.ZERO.compareTo(totalSum));
    }

}
