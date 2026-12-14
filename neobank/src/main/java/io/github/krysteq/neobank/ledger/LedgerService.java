package io.github.krysteq.neobank.ledger;

import io.github.krysteq.neobank.accounts.AccountResponse;
import io.github.krysteq.neobank.accounts.AccountService;
import io.github.krysteq.neobank.common.PageResponse;
import io.github.krysteq.neobank.ledger.domain.LedgerEntry;
import io.github.krysteq.neobank.ledger.domain.LedgerEntryRepository;
import io.github.krysteq.neobank.ledger.domain.LedgerTransaction;
import io.github.krysteq.neobank.ledger.domain.LedgerTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Service
public class LedgerService {

    private final LedgerTransactionRepository ledgerTransactionRepository;

    private final LedgerEntryRepository ledgerEntryRepository;

    private final AccountService accountService;

    public LedgerService(
            LedgerTransactionRepository ledgerTransactionRepository,
            AccountService accountService,
            LedgerEntryRepository ledgerEntryRepository
            ) {
        this.ledgerTransactionRepository = ledgerTransactionRepository;
        this.accountService = accountService;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public UUID postTransaction(TransactionType type, List<EntryRequest> entries) {

        if (entries.size() < 2) {
            throw new InvalidEntriesRequest();
        }

        for (EntryRequest entry : entries) {
            if (entry.amount().signum() == 0) {
                throw new EntryRequestAmountZeroException();
            }
        }

        HashMap<String, BigDecimal> sumByCurrency = new HashMap<>();

        for (EntryRequest entry : entries) {
            sumByCurrency.merge(entry.currency(), entry.amount(), BigDecimal::add);
        }

        for (BigDecimal sum : sumByCurrency.values()) {
            if (sum.signum() != 0) {
                throw new InvalidEntriesRequest();
            }
        }

        List<EntryRequest> sortedEntries = entries.stream()
                .sorted(Comparator.comparing(EntryRequest::accountId))
                .toList();

        LedgerTransaction transaction = ledgerTransactionRepository.save(new LedgerTransaction(type));

        for (EntryRequest entry : sortedEntries) {
            accountService.applyBalanceChange(entry.accountId(), entry.amount(), entry.currency());

            ledgerEntryRepository.save(new LedgerEntry(
                    transaction.getId(),
                    entry.accountId(),
                    entry.amount(),
                    entry.currency()
            ));
        }

        return transaction.getId();
    }

    @Transactional
    public DepositResponse deposit(UUID userId, UUID accountId, BigDecimal amount) {

        AccountResponse userAccount = accountService.getOwnedAccount(userId, accountId);
        String currency = userAccount.currency();

        UUID systemAccountId = accountService.getSystemAccountId(currency);

        List<EntryRequest> entries = List.of(
                new EntryRequest(systemAccountId, amount.negate(), currency),
                new EntryRequest(userAccount.id(), amount, currency)
        );

        UUID transactionId = postTransaction(TransactionType.DEPOSIT, entries);

        return new DepositResponse(transactionId);
    }

    @Transactional(readOnly = true)
    public PageResponse<EntryResponse> getAccountEntries(UUID userId, UUID accountId, int page, int size) {

        size = Math.min(100, Math.max(1, size));
        page = Math.max(0, page);

        AccountResponse foundAccount = accountService.getOwnedAccount(userId, accountId);

        Page<LedgerEntry> results = ledgerEntryRepository
                .findByAccountIdOrderByCreatedAtDesc(
                        accountId,
                        PageRequest.of(page, size)
                );

        List<EntryResponse> items = results.getContent().stream()
                .map(ledgerEntry -> new EntryResponse(
                        ledgerEntry.getId(),
                        ledgerEntry.getTransactionId(),
                        ledgerEntry.getAmount(),
                        ledgerEntry.getCurrency(),
                        ledgerEntry.getCreatedAt()
                )).toList();

        return new PageResponse<>(items, page, size, results.getTotalElements());




    }


}
