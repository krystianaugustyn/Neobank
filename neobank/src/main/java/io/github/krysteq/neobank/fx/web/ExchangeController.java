package io.github.krysteq.neobank.fx.web;

import io.github.krysteq.neobank.fx.ExchangeRequest;
import io.github.krysteq.neobank.fx.ExchangeResponse;
import io.github.krysteq.neobank.fx.ExchangeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class ExchangeController {

    private ExchangeService exchangeService;

    public ExchangeController(
            ExchangeService exchangeService
    ) {
        this.exchangeService = exchangeService;
    }

    @PostMapping(path="/api/exchanges")
    public ResponseEntity<ExchangeResponse> exchange(
            Authentication authentication,
            @Valid @RequestBody ExchangeRequest request
    ) {
        UUID userId = UUID.fromString(authentication.getName());
        ExchangeResponse response = exchangeService.exchange(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
