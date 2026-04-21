package com.banking.dto;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.User;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class BankingDTO {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class RegisterRequest {
        @NotBlank @Size(min = 3, max = 50) private String username;
        @NotBlank @Email private String email;
        @NotBlank @Size(min = 8) private String password;
        @NotBlank private String firstName;
        @NotBlank private String lastName;
        @NotBlank @Pattern(regexp = "^[+]?[0-9]{10,15}$") private String phoneNumber;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank private String username;
        @NotBlank private String password;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AuthResponse {
        private String token;
        private String refreshToken;
        private String tokenType;
        private Long expiresIn;
        private UserResponse user;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UserResponse {
        private Long id;
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private User.Role role;
        private boolean enabled;
        private LocalDateTime createdAt;

        public static UserResponse from(User user) {
            return UserResponse.builder()
                    .id(user.getId()).username(user.getUsername()).email(user.getEmail())
                    .firstName(user.getFirstName()).lastName(user.getLastName())
                    .phoneNumber(user.getPhoneNumber()).role(user.getRole())
                    .enabled(user.isEnabled()).createdAt(user.getCreatedAt()).build();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UpdateProfileRequest {
        @NotBlank private String firstName;
        @NotBlank private String lastName;
        @Pattern(regexp = "^[+]?[0-9]{10,15}$") private String phoneNumber;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChangePasswordRequest {
        @NotBlank private String currentPassword;
        @NotBlank @Size(min = 8) private String newPassword;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CreateAccountRequest {
        @NotNull private Account.AccountType accountType;
        @NotBlank private String currency;
        private BigDecimal initialDeposit;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AccountResponse {
        private Long id;
        private String accountNumber;
        private Account.AccountType accountType;
        private BigDecimal balance;
        private BigDecimal availableBalance;
        private Account.AccountStatus status;
        private String currency;
        private BigDecimal interestRate;
        private LocalDateTime createdAt;

        public static AccountResponse from(Account a) {
            return AccountResponse.builder()
                    .id(a.getId()).accountNumber(a.getAccountNumber()).accountType(a.getAccountType())
                    .balance(a.getBalance()).availableBalance(a.getAvailableBalance())
                    .status(a.getStatus()).currency(a.getCurrency())
                    .interestRate(a.getInterestRate()).createdAt(a.getCreatedAt()).build();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DepositRequest {
        @NotBlank private String accountNumber;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        private String description;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class WithdrawalRequest {
        @NotBlank private String accountNumber;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        private String description;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TransferRequest {
        @NotBlank private String sourceAccountNumber;
        @NotBlank private String destinationAccountNumber;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        private String description;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TransactionResponse {
        private Long id;
        private String referenceNumber;
        private Transaction.TransactionType transactionType;
        private BigDecimal amount;
        private String currency;
        private BigDecimal balanceAfter;
        private Transaction.TransactionStatus status;
        private String description;
        private String sourceAccountNumber;
        private String destinationAccountNumber;
        private LocalDateTime createdAt;
        private LocalDateTime processedAt;

        public static TransactionResponse from(Transaction t) {
            return TransactionResponse.builder()
                    .id(t.getId()).referenceNumber(t.getReferenceNumber())
                    .transactionType(t.getTransactionType()).amount(t.getAmount())
                    .currency(t.getCurrency()).balanceAfter(t.getBalanceAfter())
                    .status(t.getStatus()).description(t.getDescription())
                    .sourceAccountNumber(t.getSourceAccount() != null ? t.getSourceAccount().getAccountNumber() : null)
                    .destinationAccountNumber(t.getDestinationAccount() != null ? t.getDestinationAccount().getAccountNumber() : null)
                    .createdAt(t.getCreatedAt()).processedAt(t.getProcessedAt()).build();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public static <T> ApiResponse<T> success(String message, T data) {
            return ApiResponse.<T>builder().success(true).message(message).data(data).build();
        }
        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder().success(false).message(message).build();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PageResponse<T> {
        private List<T> content;
        private int page, size, totalPages;
        private long totalElements;
        private boolean last;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AccountSummaryResponse {
        private int totalAccounts;
        private BigDecimal totalBalance;
        private List<AccountResponse> accounts;
    }
}
