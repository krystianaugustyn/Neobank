package io.github.krysteq.neobank.fraud;

import io.github.krysteq.neobank.AbstractIntegrationTest;
import io.github.krysteq.neobank.accounts.AccountService;
import io.github.krysteq.neobank.ledger.LedgerService;
import io.github.krysteq.neobank.transfers.TransferIntegrationTest;
import io.github.krysteq.neobank.transfers.TransferRequest;
import io.github.krysteq.neobank.transfers.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@TestPropertySource(properties = "fraud.max-transfers-per-minute=5")
public class FraudIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private TransferService transferService;

    @Test
    void checkIfFraudCheckIsCorrect() throws FraudRejectedException {

        TransferIntegrationTest.initializationDTO user1 = initializeUser();
        TransferIntegrationTest.initializationDTO user2 = initializeUser();

        ledgerService.deposit(user1.userId(), user1.accountId(), new BigDecimal("15000"));

        assertThrows(FraudRejectedException.class, () ->
                transferService.transfer(
                        user1.userId(),
                        new TransferRequest(user1.accountId(), user2.accountId(), new BigDecimal("12500")),
                        "przelew-1"
                )
        );

        BigDecimal balanceUser1 = accountService.getOwnedAccount(user1.userId(), user1.accountId()).balance();
        BigDecimal balanceUser2 = accountService.getOwnedAccount(user2.userId(), user2.accountId()).balance();

        assertEquals(0, new BigDecimal("15000").compareTo(balanceUser1));
        assertEquals(0, new BigDecimal("0").compareTo(balanceUser2));

        for (int i = 1; i <= 5; i++) {
            transferService.transfer(
                    user1.userId(),
                    new TransferRequest(user1.accountId(), user2.accountId(), new BigDecimal("1000")),
                    "przelew-" + i
            );
        }

        assertThrows(FraudRejectedException.class, () ->
                transferService.transfer(
                        user1.userId(),
                        new TransferRequest(user1.accountId(), user2.accountId(), new BigDecimal("1000")),
                        "przelew-6"
                )
        );

    }
}
