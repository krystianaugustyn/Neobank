package io.github.krysteq.neobank.ledger;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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

}
