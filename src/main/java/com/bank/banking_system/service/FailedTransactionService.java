
package com.bank.banking_system.service;

import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.entity.FailedTransaction;
import com.bank.banking_system.repository.TransactionRepository;
import com.bank.banking_system.repository.FailedTransactionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
// import java.util.UUID;

@Service
public class FailedTransactionService {

    private final FailedTransactionRepository failedRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionAuditService auditService;

    // Connects failure, transaction, and audit persistence.
    public FailedTransactionService(
            FailedTransactionRepository failedRepository,
            TransactionRepository transactionRepository,
            TransactionAuditService auditService) {

        this.failedRepository = failedRepository;
        this.transactionRepository = transactionRepository;
        this.auditService = auditService;
    }

    // Saves the failed transaction, failure details, and audit record.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(
        String transactionId,
        Long accountId,
        BigDecimal amount,
        String operation,
        String reason) {

        if (accountId == null || amount == null ||
                operation == null || reason == null) {
            throw new IllegalArgumentException(
                    "Account ID, amount, operation and reason are required."
            );
        }

        String normalizedOperation = operation.toUpperCase();

        if (!normalizedOperation.equals("DEPOSIT") &&
                !normalizedOperation.equals("WITHDRAWAL") &&
                !normalizedOperation.equals("TRANSFER")) {
            throw new IllegalArgumentException(
                    "Invalid transaction operation: " + operation
            );
        }

        // String transactionId = "TXN-" + UUID.randomUUID();

        // Create failed bank transaction
        BankTransaction transaction = new BankTransaction();

        transaction.setTransactionId(transactionId);
    
        if ("DEPOSIT".equals(normalizedOperation)) {
            transaction.setDestinationAccountId(accountId);
        } else {
            // WITHDRAWAL or TRANSFER
            transaction.setSourceAccountId(accountId);
        }

        transaction.setAmount(amount);
        transaction.setTransactionType(normalizedOperation);
        transaction.setStatus("FAILED");
        transaction.setFailureReason(reason);
        transaction.setChannel("INTERNET_BANKING");
        transaction.setProcessedAt(LocalDateTime.now());

        transactionRepository.save(transaction);

        // Create failed transaction record
        FailedTransaction failure = new FailedTransaction();

        failure.setTransactionId(transactionId);
        failure.setAccountId(accountId);
        failure.setFailureCategory(normalizedOperation);
        failure.setFailureReason(reason);

        failedRepository.save(failure);

        // Save transaction audit
        auditService.saveAudit(
                transactionId,
                accountId,
                normalizedOperation,
                "FAILED",
                reason
        );
    }

    // Returns all failed transactions from newest to oldest.
    @Transactional(readOnly = true)
    public List<FailedTransaction> getAllFailures() {
        return failedRepository.findAllByOrderByCreatedAtDesc();
    }

    // Returns a validated page of failed transaction records.
    @Transactional(readOnly = true)
    public Page<FailedTransaction> getFailuresPage(int page, int size) {
        if (page < 0 || size <= 0 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be 0 or greater and size must be between 1 and 100.");
        }
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "failureId")));
        return failedRepository.findAll(pageable);
    }
}
