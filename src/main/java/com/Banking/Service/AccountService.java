package com.banking.service;

import com.banking.dto.BankingDTO.*;
import com.banking.exception.Exceptions.*;
import com.banking.model.Account;
import com.banking.model.User;
import com.banking.repository.AccountRepository;
import com.banking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor @Slf4j @Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountResponse createAccount(String username, CreateAccountRequest req) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        BigDecimal deposit = req.getInitialDeposit() != null ? req.getInitialDeposit() : BigDecimal.ZERO;
        Account account = Account.builder()
                .accountType(req.getAccountType()).currency(req.getCurrency())
                .balance(deposit).availableBalance(deposit).user(user).build();
        switch (req.getAccountType()) {
            case SAVINGS      -> account.setInterestRate(new BigDecimal("3.50"));
            case FIXED_DEPOSIT-> account.setInterestRate(new BigDecimal("6.25"));
            case CHECKING     -> account.setOverdraftLimit(new BigDecimal("500.00"));
            default           -> {}
        }
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String accountNumber, String username) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        verifyOwnership(account, username);
        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getUserAccounts(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return accountRepository.findByUser(user).stream()
                .map(AccountResponse::from).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountSummaryResponse getAccountSummary(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<Account> accounts = accountRepository.findActiveAccountsByUserId(user.getId());
        BigDecimal total = accounts.stream().map(Account::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
        return AccountSummaryResponse.builder().totalAccounts(accounts.size()).totalBalance(total)
                .accounts(accounts.stream().map(AccountResponse::from).collect(Collectors.toList())).build();
    }

    public AccountResponse freezeAccount(String accountNumber, String username) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        verifyOwnership(account, username);
        account.setStatus(Account.AccountStatus.FROZEN);
        return AccountResponse.from(accountRepository.save(account));
    }

    public AccountResponse unfreezeAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        account.setStatus(Account.AccountStatus.ACTIVE);
        return AccountResponse.from(accountRepository.save(account));
    }

    public AccountResponse closeAccount(String accountNumber, String username) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        verifyOwnership(account, username);
        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0)
            throw new IllegalStateException("Cannot close account with positive balance");
        account.setStatus(Account.AccountStatus.CLOSED);
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream().map(AccountResponse::from).collect(Collectors.toList());
    }

    Account findAndValidateAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
        if (account.getStatus() == Account.AccountStatus.FROZEN)
            throw new AccountFrozenException("Account is frozen: " + accountNumber);
        if (account.getStatus() == Account.AccountStatus.CLOSED)
            throw new AccountFrozenException("Account is closed: " + accountNumber);
        return account;
    }

    Account save(Account account) { return accountRepository.save(account); }

    private void verifyOwnership(Account account, String username) {
        if (!account.getUser().getUsername().equals(username))
            throw new UnauthorizedAccessException("Access denied to account: " + account.getAccountNumber());
    }
}
