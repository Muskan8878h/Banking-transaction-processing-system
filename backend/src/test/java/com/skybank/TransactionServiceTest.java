package com.skybank;

import com.skybank.exception.InsufficientBalanceException;
import com.skybank.exception.InvalidTransactionException;
import com.skybank.model.dto.TransactionRequest;
import com.skybank.model.dto.TransactionResponse;
import com.skybank.model.entity.Account;
import com.skybank.model.entity.Transaction;
import com.skybank.repository.*;
import com.skybank.service.TransactionService;
import com.skybank.util.TransactionIdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private AccountRepository accountRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private TransactionAuditRepository auditRepository;
    @Mock private FailedTransactionRepository failedTransactionRepository;
    @Mock private ExecutorService transactionExecutor;

    @InjectMocks
    private TransactionService transactionService;

    private Account sourceAccount;
    private Account destAccount;

    @BeforeEach
    void setUp() {
        sourceAccount = Account.builder()
                .accountId("ACC-001")
                .balance(new BigDecimal("1000"))
                .status(Account.AccountStatus.ACTIVE)
                .build();
        destAccount = Account.builder()
                .accountId("ACC-002")
                .balance(new BigDecimal("500"))
                .status(Account.AccountStatus.ACTIVE)
                .build();
        // Default stubs for lock queries
        when(accountRepository.findByIdWithLock(eq("ACC-001"))).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByIdWithLock(eq("ACC-002"))).thenReturn(Optional.of(destAccount));
        // Save returns the entity passed
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArgument(0));
        // No-op for audit and failure logs
        doNothing().when(auditRepository).save(any());
        doNothing().when(failedTransactionRepository).save(any());
    }

    @Test
    void deposit_successful() {
        TransactionRequest req = TransactionRequest.builder()
                .transactionId(TransactionIdGenerator.generate())
                .sourceAccountId("ACC-001")
                .amount(new BigDecimal("200"))
                .type("DEPOSIT")
                .build();
        TransactionResponse resp = transactionService.process(req);
        assertEquals("SUCCESS", resp.getStatus());
        assertEquals(new BigDecimal("1200"), sourceAccount.getBalance());
    }

    @Test
    void withdrawal_insufficientBalance_throws() {
        TransactionRequest req = TransactionRequest.builder()
                .transactionId(TransactionIdGenerator.generate())
                .sourceAccountId("ACC-001")
                .amount(new BigDecimal("2000"))
                .type("WITHDRAWAL")
                .build();
        assertThrows(InsufficientBalanceException.class, () -> transactionService.process(req));
        // Balance should remain unchanged
        assertEquals(new BigDecimal("1000"), sourceAccount.getBalance());
    }

    @Test
    void transfer_successful() {
        TransactionRequest req = TransactionRequest.builder()
                .transactionId(TransactionIdGenerator.generate())
                .sourceAccountId("ACC-001")
                .destinationAccountId("ACC-002")
                .amount(new BigDecimal("300"))
                .type("TRANSFER")
                .build();
        TransactionResponse resp = transactionService.process(req);
        assertEquals("SUCCESS", resp.getStatus());
        assertEquals(new BigDecimal("700"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("800"), destAccount.getBalance());
    }

    @Test
    void transfer_sameAccount_invalid() {
        TransactionRequest req = TransactionRequest.builder()
                .transactionId(TransactionIdGenerator.generate())
                .sourceAccountId("ACC-001")
                .destinationAccountId("ACC-001")
                .amount(new BigDecimal("100"))
                .type("TRANSFER")
                .build();
        assertThrows(InvalidTransactionException.class, () -> transactionService.process(req));
    }

    @Test
    void idempotent_transaction_returnsExisting() {
        String txnId = TransactionIdGenerator.generate();
        Transaction existing = Transaction.builder()
                .transactionId(txnId)
                .sourceAccountId("ACC-001")
                .type(Transaction.TransactionType.DEPOSIT)
                .status(Transaction.TransactionStatus.SUCCESS)
                .amount(new BigDecimal("100"))
                .processedAt(LocalDateTime.now())
                .build();
        when(transactionRepository.findByTransactionId(eq(txnId))).thenReturn(Optional.of(existing));
        TransactionRequest req = TransactionRequest.builder()
                .transactionId(txnId)
                .sourceAccountId("ACC-001")
                .amount(new BigDecimal("100"))
                .type("DEPOSIT")
                .build();
        TransactionResponse resp = transactionService.process(req);
        assertEquals("SUCCESS", resp.getStatus());
        // No balance change because it is idempotent (service does not modify account on duplicate)
        assertEquals(new BigDecimal("1000"), sourceAccount.getBalance());
    }
}
