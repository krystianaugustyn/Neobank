package io.github.krysteq.neobank.accounts;

import io.github.krysteq.neobank.accounts.domain.Account;
import io.github.krysteq.neobank.accounts.domain.AccountRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    private final EntityManager entityManager;

    public AccountService(
            AccountRepository accountRepository,
            EntityManager entityManager
    ) {
        this.accountRepository = accountRepository;
        this.entityManager = entityManager;
    }

    public AccountResponse addAccountToLoggedUser(UUID userId, AddAccountDTO dto) {
        String currency = dto.currency();

        Account newAccount = new Account(userId, currency);
        accountRepository.save(newAccount);

        return new AccountResponse(
                newAccount.getId(),
                newAccount.getBalance(),
                newAccount.getCurrency()
        );

    }

    public List<AccountResponse> getUserAccounts(UUID userId) {

        return accountRepository.findByUserId(userId)
                .stream().map(account -> new AccountResponse(
                        account.getId(),
                        account.getBalance(),
                        account.getCurrency()
                )).toList();
    }

    @Transactional
    public void applyBalanceChange(UUID accountId, BigDecimal delta, String currency) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(AccountNotFoundException::new);

        if (!account.getCurrency().equals(currency)) {
            throw new CurrencyMismatchException();
        }

        entityManager.refresh(account);

        account.applyDelta(delta);
    }

    public AccountResponse getOwnedAccount(UUID userId, UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .filter(a -> userId.equals(a.getUserId()))
                .orElseThrow(AccountNotFoundException::new);

        return new AccountResponse(account.getId(), account.getBalance(), account.getCurrency());
    }

    public UUID getSystemAccountId(String currency) {
        return accountRepository.findByTypeAndCurrency(AccountType.SYSTEM, currency)
                .orElseThrow(() -> new AccountNotFoundException())
                .getId();
    }

    public AccountResponse getTransferTarget(UUID accountId) {

        Account foundAccount = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException());

        if (foundAccount.getType() == AccountType.SYSTEM) {
            throw new AccountNotFoundException();
        }

        return new AccountResponse(
                foundAccount.getId(),
                foundAccount.getBalance(),
                foundAccount.getCurrency()
        );
    }

    public UUID getOwnerId(UUID accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException());

        return account.getUserId();
    }
}
