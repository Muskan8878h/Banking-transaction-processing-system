package com.skybank;

import com.skybank.model.dto.AccountDTO;
import com.skybank.model.entity.Account;
import com.skybank.model.entity.Customer;
import com.skybank.repository.AccountRepository;
import com.skybank.repository.CustomerRepository;
import com.skybank.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock private AccountRepository accountRepository;
    @Mock private CustomerRepository customerRepository;

    @InjectMocks
    private AccountService accountService;

    private Customer testCustomer;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
            .customerId(1L)
            .name("Jane Doe")
            .email("jane@skybank.com")
            .build();

        testAccount = Account.builder()
            .accountId("ACC-100")
            .customer(testCustomer)
            .balance(new BigDecimal("25000.00"))
            .accountType(Account.AccountType.SAVINGS)
            .status(Account.AccountStatus.ACTIVE)
            .createdAt(LocalDateTime.now())
            .build();
    }

    @Test
    void getAccountsByCustomerId_ReturnsAccountList() {
        when(accountRepository.findByCustomer_CustomerId(1L)).thenReturn(List.of(testAccount));
        when(accountRepository.countTransactionsByAccountId("ACC-100")).thenReturn(5L);

        List<AccountDTO> result = accountService.getAccountsByCustomerId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        AccountDTO dto = result.get(0);
        assertEquals("ACC-100", dto.getAccountId());
        assertEquals("Jane Doe", dto.getCustomerName());
        assertEquals(new BigDecimal("25000.00"), dto.getBalance());
        assertEquals("SAVINGS", dto.getAccountType());
        assertEquals("ACTIVE", dto.getStatus());
        assertEquals(5L, dto.getTransactionCount());
    }

    @Test
    void getAccountsByCustomerId_NoAccounts_ReturnsEmptyList() {
        when(accountRepository.findByCustomer_CustomerId(99L)).thenReturn(List.of());

        List<AccountDTO> result = accountService.getAccountsByCustomerId(99L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllAccounts_ReturnsAllAccounts() {
        Account account2 = Account.builder()
            .accountId("ACC-200")
            .customer(testCustomer)
            .balance(new BigDecimal("50000.00"))
            .accountType(Account.AccountType.CURRENT)
            .status(Account.AccountStatus.ACTIVE)
            .createdAt(LocalDateTime.now())
            .build();

        when(accountRepository.findAll()).thenReturn(List.of(account2, testAccount));
        when(accountRepository.countTransactionsByAccountId(any())).thenReturn(0L);

        List<AccountDTO> result = accountService.getAllAccounts();

        assertEquals(2, result.size());
        assertEquals("ACC-200", result.get(0).getAccountId());
        assertEquals(new BigDecimal("50000.00"), result.get(0).getBalance());
    }
}
