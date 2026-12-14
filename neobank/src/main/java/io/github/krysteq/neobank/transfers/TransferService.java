package io.github.krysteq.neobank.transfers;

import io.github.krysteq.neobank.accounts.AccountResponse;
import io.github.krysteq.neobank.accounts.AccountService;
import io.github.krysteq.neobank.accounts.CurrencyMismatchException;
import io.github.krysteq.neobank.common.PageResponse;
import io.github.krysteq.neobank.common.events.TransferCompletedEvent;
import io.github.krysteq.neobank.common.outbox.OutboxService;
import io.github.krysteq.neobank.fraud.FraudService;
import io.github.krysteq.neobank.ledger.EntryRequest;
import io.github.krysteq.neobank.ledger.LedgerService;
import io.github.krysteq.neobank.ledger.TransactionType;
import io.github.krysteq.neobank.transfers.domain.Transfer;
import io.github.krysteq.neobank.transfers.domain.TransferRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransferService {

    private final AccountService accountService;

    private final LedgerService ledgerService;

    private final TransferRepository transferRepository;

    private final FraudService fraudService;

    private final OutboxService outboxService;

    public TransferService(
            AccountService accountService,
            LedgerService ledgerService,
            TransferRepository transferRepository,
            FraudService fraudService,
            OutboxService outboxService
    ) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
        this.transferRepository = transferRepository;
        this.fraudService = fraudService;
        this.outboxService = outboxService;
    }

    @Transactional
    public TransferResponse transfer(UUID userId, TransferRequest dto, String idempotencyKey) {

        AccountResponse userAccount = accountService.getOwnedAccount(userId, dto.fromAccountId());
        AccountResponse transferTarget = accountService.getTransferTarget(dto.toAccountId());

        Optional<Transfer> transferIfExist = transferRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);

        if (transferIfExist.isPresent()) {

            Transfer currTransfer = transferIfExist.get();

            if (currTransfer.getFromAccountId().equals(userAccount.id()) &&
                    currTransfer.getToAccountId().equals(transferTarget.id()) &&
                    currTransfer.getAmount().compareTo(dto.amount()) == 0
            ) {
                return new TransferResponse(
                        currTransfer.getId(),
                        currTransfer.getStatus(),
                        currTransfer.getAmount(),
                        currTransfer.getCurrency()
                );

            } else {

                throw new IdempotencyKeyReusedException();
            }
        }

        if (userAccount.id().equals(transferTarget.id())) {
            throw new SameAccountTransferException();
        }

        if (!userAccount.currency().equals(transferTarget.currency())) {
            throw new CurrencyMismatchException();
        }

        fraudService.check(userId, dto.amount(), userAccount.currency());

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
                transferId,
                userId,
                idempotencyKey
        );

        Transfer saved = transferRepository.save(transfer);

        TransferCompletedEvent event = new TransferCompletedEvent(
                saved.getId(),
                accountService.getOwnerId(userAccount.id()),
                accountService.getOwnerId(transferTarget.id()),
                userAccount.id(),
                transferTarget.id(),
                dto.amount(),
                userAccount.currency(),
                Instant.now()
        );

        outboxService.record("TRANSFER", transfer.getId(), "TransferCompleted", event);

        fraudService.record(userId, dto.amount(), userAccount.currency());

        return new TransferResponse(
                transfer.getId(),
                transfer.getStatus(),
                transfer.getAmount(),
                transfer.getCurrency()
        );

    }

    @Transactional(readOnly = true)
    public PageResponse<TransferHistoryItem> getUserTransfers(UUID userId, int page, int size) {

        size = Math.min(100, Math.max(1, size));
        page = Math.max(0, page);

        List<UUID> userAccountsIds = accountService.getUserAccounts(userId)
                .stream().map(accRes -> accRes.id()).toList();

        if (userAccountsIds.isEmpty()) {
            return new PageResponse<>(List.of(), page, size, 0);
        }

        Page<Transfer> result = transferRepository.findForAccounts(
                userAccountsIds,
                PageRequest.of(page, size)
        );

        List<TransferHistoryItem> items = result.getContent().stream()
                .map(transfer -> new TransferHistoryItem(
                        transfer.getId(),
                        transfer.getFromAccountId(),
                        transfer.getToAccountId(),
                        transfer.getAmount(),
                        transfer.getCurrency(),
                        transfer.getStatus(),
                        transfer.getCreatedAt(),
                        userAccountsIds.contains(transfer.getFromAccountId())
                                ? TransferDirection.OUTGOING
                                : TransferDirection.INCOMING
                ))
                .toList();

        return new PageResponse<>(items, page, size, result.getTotalElements());
    }


}
