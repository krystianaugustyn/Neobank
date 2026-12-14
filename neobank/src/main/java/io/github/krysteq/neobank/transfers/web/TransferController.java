package io.github.krysteq.neobank.transfers.web;

import io.github.krysteq.neobank.common.PageResponse;
import io.github.krysteq.neobank.transfers.TransferHistoryItem;
import io.github.krysteq.neobank.transfers.TransferRequest;
import io.github.krysteq.neobank.transfers.TransferResponse;
import io.github.krysteq.neobank.transfers.TransferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class TransferController {

    private final TransferService transferService;

    public TransferController(
            TransferService transferService
    ) {
        this.transferService = transferService;
    }

    @PostMapping(path="/api/transfers")
    public ResponseEntity<TransferResponse> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest dto,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey
    ) {
        UUID userId = UUID.fromString(authentication.getName());

        TransferResponse response = transferService.transfer(userId, dto, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping(path = "/api/transfers")
    public PageResponse<TransferHistoryItem> history(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID userId = UUID.fromString(authentication.getName());

        return transferService.getUserTransfers(userId, page, size);
    }
}
