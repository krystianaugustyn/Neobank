package io.github.krysteq.neobank.accounts.web;

import io.github.krysteq.neobank.accounts.AccountResponse;
import io.github.krysteq.neobank.accounts.AccountService;
import io.github.krysteq.neobank.accounts.AddAccountDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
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

    @GetMapping(path="/api/accounts")
    public List<AccountResponse> getUserAccounts(Authentication authentication) {
        UUID id = UUID.fromString(authentication.getName());
        return accountService.getUserAccounts(id);
    }
}
