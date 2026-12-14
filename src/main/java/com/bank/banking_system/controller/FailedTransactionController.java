
package com.bank.banking_system.controller;

import com.bank.banking_system.dto.AccountIdentity;
import com.bank.banking_system.dto.FailedTransactionView;
import com.bank.banking_system.entity.FailedTransaction;
import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.service.FailedTransactionService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/failed-transactions")
@CrossOrigin(origins = "http://localhost:5173")
public class FailedTransactionController {

    private final FailedTransactionService service;
    private final AccountRepository accountRepository;

    // Connects failed-transaction routes to their data services.
    public FailedTransactionController(
            FailedTransactionService service,
            AccountRepository accountRepository) {
        this.service = service;
        this.accountRepository = accountRepository;
    }

    // Returns a page of failed transactions for administrators.
    @GetMapping
    public Page<FailedTransactionView> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        boolean admin = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                    a.getAuthority().equals("ROLE_ADMIN"));

        if (!admin) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Admin access required"
            );
        }

        Page<FailedTransaction> failures = service.getFailuresPage(page, size);
        Set<Long> accountIds = failures.stream()
                .map(FailedTransaction::getAccountId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, AccountIdentity> accountIdentities = accountIds.isEmpty()
                ? Map.of()
                : accountRepository
                        .findAccountIdentitiesByAccountIdIn(accountIds)
                        .stream()
                        .collect(Collectors.toMap(
                                AccountIdentity::accountId,
                                Function.identity()));

        return failures.map(failure -> {
            AccountIdentity account = failure.getAccountId() == null
                    ? null
                    : accountIdentities.get(failure.getAccountId());
            return new FailedTransactionView(
                    failure.getFailureId(),
                    failure.getTransactionId(),
                    account == null ? null : account.customerName(),
                    account == null ? null : account.accountNumber(),
                    failure.getFailureCategory(),
                    failure.getFailureReason(),
                    failure.getCreatedAt());
        });
    }
}
