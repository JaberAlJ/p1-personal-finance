package com.example.finance.account.controller;

import com.example.finance.account.dto.*;
import com.example.finance.account.service.AccountService;
import com.example.finance.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;
    private final UserService userService;

    public AccountController(
            AccountService accountService,
            UserService userService
    ) {
        this.accountService = accountService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateAccountRequest request
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(accountService.create(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> findAll(
            Authentication authentication
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity.ok(
                accountService.findAll(userId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> findById(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity.ok(
                accountService.findById(userId, id)
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AccountResponse> update(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAccountRequest request
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity.ok(
                accountService.update(userId, id, request)
        );
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<AccountBalanceResponse> getBalance(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity.ok(
                accountService.getBalance(userId, id)
        );
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<Void> archive(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = currentUserId(authentication);

        accountService.archive(userId, id);

        return ResponseEntity.noContent().build();
    }

    private UUID currentUserId(Authentication authentication) {
        return userService
                .getByEmail(authentication.getName())
                .getId();
    }
}