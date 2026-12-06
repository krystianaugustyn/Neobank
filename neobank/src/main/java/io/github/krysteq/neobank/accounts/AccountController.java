package io.github.krysteq.neobank.accounts;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(
            AccountService accountService
    ) {
        this.accountService = accountService;
    }

    @PostMapping(path="/api/accounts")
    public ResponseEntity<AccountResponse> addAccountToLoggedUser(
            Authentication authentication,
            @Valid @RequestBody AddAccountDTO dto
    ) {
        UUID id = UUID.fromString(authentication.getName());
        AccountResponse response = accountService.addAccountToLoggedUser(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
