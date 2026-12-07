package io.github.krysteq.neobank.transfers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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
            @Valid @RequestBody TransferRequest dto
    ) {
        UUID userId = UUID.fromString(authentication.getName());

        TransferResponse response = transferService.transfer(userId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
