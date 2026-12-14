package io.github.krysteq.neobank.ledger.web;

import io.github.krysteq.neobank.common.PageResponse;
import io.github.krysteq.neobank.ledger.DepositRequest;
import io.github.krysteq.neobank.ledger.DepositResponse;
import io.github.krysteq.neobank.ledger.EntryResponse;
import io.github.krysteq.neobank.ledger.LedgerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping(path="/api/deposits")
    public ResponseEntity<DepositResponse> deposit(
            Authentication authentication,
            @Valid @RequestBody DepositRequest depositRequest
    ) {
        UUID userId = UUID.fromString(authentication.getName());

        DepositResponse response = ledgerService.deposit(userId, depositRequest.accountId(), depositRequest.amount());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping(path="/api/accounts/{accountId}/entries")
    public PageResponse<EntryResponse> getAccountEntries(
            Authentication authentication,
            @PathVariable UUID accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID userId = UUID.fromString(authentication.getName());

        return ledgerService.getAccountEntries(userId, accountId, page, size);

    }

}
