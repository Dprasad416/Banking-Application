package com.banking.controller;

import com.banking.dto.BankingDTO.*;
import com.banking.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    @Operation(summary = "Deposit money into an account")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            @Valid @RequestBody DepositRequest request, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Deposit successful",
                transactionService.deposit(request, user.getUsername())));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw money from an account")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            @Valid @RequestBody WithdrawalRequest request, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Withdrawal successful",
                transactionService.withdraw(request, user.getUsername())));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer money between accounts")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(
            @Valid @RequestBody TransferRequest request, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Transfer successful",
                transactionService.transfer(request, user.getUsername())));
    }

    @GetMapping("/history/{accountNumber}")
    @Operation(summary = "Get transaction history for an account")
    public ResponseEntity<ApiResponse<PageResponse<TransactionResponse>>> history(
            @PathVariable String accountNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("History retrieved",
                transactionService.getHistory(accountNumber, user.getUsername(), page, size)));
    }

    @GetMapping("/{referenceNumber}")
    @Operation(summary = "Get transaction by reference number")
    public ResponseEntity<ApiResponse<TransactionResponse>> get(@PathVariable String referenceNumber) {
        return ResponseEntity.ok(ApiResponse.success("Transaction retrieved",
                transactionService.getTransaction(referenceNumber)));
    }

    @GetMapping("/history/{accountNumber}/range")
    @Operation(summary = "Get transactions within a date range")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> range(
            @PathVariable String accountNumber,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved",
                transactionService.getByDateRange(accountNumber, user.getUsername(), start, end)));
    }
}
