package io.github.krysteq.neobank.accounts;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(
            AccountRepository accountRepository
    ) {
        this.accountRepository = accountRepository;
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
}
