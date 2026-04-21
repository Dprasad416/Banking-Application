package com.banking.controller;

import com.banking.dto.BankingDTO.*;
import com.banking.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @Operation(summary = "Create a new account")
    public ResponseEntity<ApiResponse<AccountResponse>> create(
            @Valid @RequestBody CreateAccountRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created", accountService.createAccount(user.getUsername(), request)));
    }

    @GetMapping
    @Operation(summary = "Get all accounts for current user")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAll(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Accounts retrieved", accountService.getUserAccounts(user.getUsername())));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get account summary with total balance")
    public ResponseEntity<ApiResponse<AccountSummaryResponse>> summary(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Summary retrieved", accountService.getAccountSummary(user.getUsername())));
    }

    @GetMapping("/{accountNumber}")
    @Operation(summary = "Get account by account number")
    public ResponseEntity<ApiResponse<AccountResponse>> get(
            @PathVariable String accountNumber, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Account retrieved",
                accountService.getAccount(accountNumber, user.getUsername())));
    }

    @PutMapping("/{accountNumber}/freeze")
    @Operation(summary = "Freeze an account")
    public ResponseEntity<ApiResponse<AccountResponse>> freeze(
            @PathVariable String accountNumber, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Account frozen",
                accountService.freezeAccount(accountNumber, user.getUsername())));
    }

    @PutMapping("/{accountNumber}/close")
    @Operation(summary = "Close an account")
    public ResponseEntity<ApiResponse<AccountResponse>> close(
            @PathVariable String accountNumber, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Account closed",
                accountService.closeAccount(accountNumber, user.getUsername())));
    }
}
