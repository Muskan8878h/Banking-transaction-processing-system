package com.skybank.service;

import com.skybank.exception.AccountNotFoundException;
import com.skybank.model.dto.AccountDTO;
import com.skybank.model.entity.Account;
import com.skybank.model.entity.Customer;
import com.skybank.repository.AccountRepository;
import com.skybank.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public Account getAccount(String accountId) {
        return accountRepository.findById(accountId)
            .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    @Transactional(readOnly = true)
    public AccountDTO getAccountById(String accountId) {
        return toDTO(getAccount(accountId));
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomer_CustomerId(customerId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getMyAccounts() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Customer customer = customerRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Customer not found: " + username));
        return accountRepository.findByCustomer_CustomerId(customer.getCustomerId()).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public Account createAccount(String customerId, Account.AccountType type, BigDecimal initialBalance) {
        Customer customer = customerRepository.findById(Long.parseLong(customerId))
            .orElseThrow(() -> new RuntimeException("Customer not found: " + customerId));

        long count = accountRepository.findByCustomer_CustomerId(customer.getCustomerId()).size();
        String accountId = "ACC" + (1000 + count + (customer.getCustomerId() * 100));

        Account account = Account.builder()
            .accountId(accountId)
            .customer(customer)
            .accountType(type)
            .balance(initialBalance != null ? initialBalance : BigDecimal.ZERO)
            .status(Account.AccountStatus.ACTIVE)
            .build();

        Account saved = accountRepository.save(account);
        log.info("Account created: accountId={} customerId={} type={}", saved.getAccountId(), customerId, type);
        return saved;
    }

    @Transactional
    public Account updateStatus(String accountId, Account.AccountStatus status) {
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new AccountNotFoundException(accountId));
        account.setStatus(status);
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    private AccountDTO toDTO(Account a) {
        return AccountDTO.builder()
            .accountId(a.getAccountId())
            .customerId(a.getCustomer() != null ? a.getCustomer().getCustomerId() : null)
            .customerName(a.getCustomer() != null ? a.getCustomer().getName() : null)
            .accountType(a.getAccountType().name())
            .balance(a.getBalance())
            .status(a.getStatus().name())
            .createdAt(a.getCreatedAt())
            .transactionCount(accountRepository.countTransactionsByAccountId(a.getAccountId()))
            .build();
    }
}
