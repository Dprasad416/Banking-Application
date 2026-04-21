package com.banking.service;

import com.banking.dto.BankingDTO.*;
import com.banking.exception.Exceptions.*;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.Transaction.*;
import com.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor @Slf4j @Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    public TransactionResponse deposit(DepositRequest req, String username) {
        Account account = accountService.findAndValidateAccount(req.getAccountNumber());
        if (!account.getUser().getUsername().equals(username)) throw new UnauthorizedAccessException("Access denied");
        account.setBalance(account.getBalance().add(req.getAmount()));
        account.setAvailableBalance(account.getAvailableBalance().add(req.getAmount()));
        accountService.save(account);
        return TransactionResponse.from(transactionRepository.save(Transaction.builder()
                .transactionType(TransactionType.DEPOSIT).amount(req.getAmount())
                .currency(account.getCurrency()).balanceAfter(account.getBalance())
                .status(TransactionStatus.COMPLETED)
                .description(req.getDescription() != null ? req.getDescription() : "Deposit")
                .destinationAccount(account).processedAt(LocalDateTime.now()).build()));
    }

    public TransactionResponse withdraw(WithdrawalRequest req, String username) {
        Account account = accountService.findAndValidateAccount(req.getAccountNumber());
        if (!account.getUser().getUsername().equals(username)) throw new UnauthorizedAccessException("Access denied");
        BigDecimal limit = account.getBalance();
        if (account.getOverdraftLimit() != null) limit = limit.add(account.getOverdraftLimit());
        if (req.getAmount().compareTo(limit) > 0)
            throw new InsufficientFundsException("Insufficient funds. Available: " + account.getAvailableBalance());
        account.setBalance(account.getBalance().subtract(req.getAmount()));
        account.setAvailableBalance(account.getAvailableBalance().subtract(req.getAmount()));
        accountService.save(account);
        return TransactionResponse.from(transactionRepository.save(Transaction.builder()
                .transactionType(TransactionType.WITHDRAWAL).amount(req.getAmount())
                .currency(account.getCurrency()).balanceAfter(account.getBalance())
                .status(TransactionStatus.COMPLETED)
                .description(req.getDescription() != null ? req.getDescription() : "Withdrawal")
                .sourceAccount(account).processedAt(LocalDateTime.now()).build()));
    }

    public TransactionResponse transfer(TransferRequest req, String username) {
        if (req.getSourceAccountNumber().equals(req.getDestinationAccountNumber()))
            throw new IllegalArgumentException("Cannot transfer to the same account");
        Account source = accountService.findAndValidateAccount(req.getSourceAccountNumber());
        Account dest   = accountService.findAndValidateAccount(req.getDestinationAccountNumber());
        if (!source.getUser().getUsername().equals(username)) throw new UnauthorizedAccessException("Access denied");
        if (req.getAmount().compareTo(source.getAvailableBalance()) > 0)
            throw new InsufficientFundsException("Insufficient funds. Available: " + source.getAvailableBalance());
        source.setBalance(source.getBalance().subtract(req.getAmount()));
        source.setAvailableBalance(source.getAvailableBalance().subtract(req.getAmount()));
        dest.setBalance(dest.getBalance().add(req.getAmount()));
        dest.setAvailableBalance(dest.getAvailableBalance().add(req.getAmount()));
        accountService.save(source); accountService.save(dest);
        return TransactionResponse.from(transactionRepository.save(Transaction.builder()
                .transactionType(TransactionType.TRANSFER).amount(req.getAmount())
                .currency(source.getCurrency()).balanceAfter(source.getBalance())
                .status(TransactionStatus.COMPLETED)
                .description(req.getDescription() != null ? req.getDescription() : "Transfer")
                .sourceAccount(source).destinationAccount(dest).processedAt(LocalDateTime.now()).build()));
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> getHistory(String accountNumber, String username, int page, int size) {
        Account account = accountService.findAndValidateAccount(accountNumber);
        if (!account.getUser().getUsername().equals(username)) throw new UnauthorizedAccessException("Access denied");
        Page<Transaction> p = transactionRepository.findBySourceAccountOrDestinationAccountOrderByCreatedAtDesc(
                account, account, PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return PageResponse.<TransactionResponse>builder()
                .content(p.getContent().stream().map(TransactionResponse::from).collect(Collectors.toList()))
                .page(page).size(size).totalElements(p.getTotalElements())
                .totalPages(p.getTotalPages()).last(p.isLast()).build();
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(String ref) {
        return TransactionResponse.from(transactionRepository.findByReferenceNumber(ref)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + ref)));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getByDateRange(String accountNumber, String username,
                                                     LocalDateTime start, LocalDateTime end) {
        Account account = accountService.findAndValidateAccount(accountNumber);
        if (!account.getUser().getUsername().equals(username)) throw new UnauthorizedAccessException("Access denied");
        return transactionRepository.findByAccountIdAndDateRange(account.getId(), start, end)
                .stream().map(TransactionResponse::from).collect(Collectors.toList());
    }
}
