package io.github.krysteq.neobank.transfers;

import io.github.krysteq.neobank.accounts.AccountResponse;
import io.github.krysteq.neobank.accounts.AccountService;
import io.github.krysteq.neobank.accounts.CurrencyMismatchException;
import io.github.krysteq.neobank.ledger.EntryRequest;
import io.github.krysteq.neobank.ledger.LedgerService;
import io.github.krysteq.neobank.ledger.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TransferService {

    private final AccountService accountService;

    private final LedgerService ledgerService;

    private final TransferRepository transferRepository;

    public TransferService(
            AccountService accountService,
            LedgerService ledgerService,
            TransferRepository transferRepository
    ) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferResponse transfer(UUID userId, TransferRequest dto) {

        AccountResponse userAccount = accountService.getOwnedAccount(userId, dto.fromAccountId());
        AccountResponse transferTarget = accountService.getTransferTarget(dto.toAccountId());

        if (userAccount.id().equals(transferTarget.id())) {
            throw new SameAccountTransferException();
        }

        if (!userAccount.currency().equals(transferTarget.currency())) {
            throw new CurrencyMismatchException();
        }

        List<EntryRequest> entries = List.of(
                new EntryRequest(
                        userAccount.id(),
                        dto.amount().negate(),
                        userAccount.currency()),

                new EntryRequest(
                        transferTarget.id(),
                        dto.amount(),
                        transferTarget.currency()
                )
        );

        UUID transferId = ledgerService.postTransaction(TransactionType.TRANSFER, entries);

        Transfer transfer = new Transfer(
                dto.fromAccountId(),
                dto.toAccountId(),
                dto.amount(),
                userAccount.currency(),
                TransferStatus.COMPLETED,
                transferId
        );

        transferRepository.save(transfer);

        return new TransferResponse(
                transfer.getId(),
                transfer.getStatus(),
                transfer.getAmount(),
                transfer.getCurrency()
        );

    }
}
