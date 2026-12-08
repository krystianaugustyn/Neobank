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
import java.util.UUID;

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
}
