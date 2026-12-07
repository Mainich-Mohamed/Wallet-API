package com.walletapi.controller;

import com.walletapi.dto.AccountResponse;
import com.walletapi.dto.AmountRequest;
import com.walletapi.dto.OpenAccountRequest;
import com.walletapi.dto.StatusChangeRequest;
import com.walletapi.model.Account;
import com.walletapi.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> open(@AuthenticationPrincipal UUID userId,
                                                @Valid @RequestBody OpenAccountRequest request) {
        Account account = accountService.openAccount(userId, request.currency());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(account.getId())
                .toUri();
        return ResponseEntity.created(location).body(AccountResponse.from(account));
    }

    @GetMapping("/{id}")
    public AccountResponse get(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) {
        return AccountResponse.from(accountService.getOwnedAccount(id, userId));
    }

    @PostMapping("/{id}/deposit")
    public AccountResponse deposit(@AuthenticationPrincipal UUID userId, @PathVariable UUID id,
                                   @Valid @RequestBody AmountRequest request) {
        accountService.getOwnedAccount(id, userId);
        return AccountResponse.from(accountService.deposit(id, request.amount()));
    }

    @PostMapping("/{id}/withdraw")
    public AccountResponse withdraw(@AuthenticationPrincipal UUID userId, @PathVariable UUID id,
                                    @Valid @RequestBody AmountRequest request) {
        accountService.getOwnedAccount(id, userId);
        return AccountResponse.from(accountService.withdraw(id, request.amount()));
    }

    @PatchMapping("/{id}/status")
    public AccountResponse changeStatus(@AuthenticationPrincipal UUID userId, @PathVariable UUID id,
                                        @Valid @RequestBody StatusChangeRequest request) {
        accountService.getOwnedAccount(id, userId);
        return AccountResponse.from(accountService.changeStatus(id, request.status()));
    }
}
