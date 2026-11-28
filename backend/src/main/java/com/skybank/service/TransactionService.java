package com.skybank.service;

import com.skybank.exception.*;
import com.skybank.model.dto.TransactionRequest;
import com.skybank.model.dto.TransactionResponse;
import com.skybank.model.entity.*;
import com.skybank.repository.*;
import com.skybank.util.LoggingUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

@Service
@Slf4j
public class TransactionService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionAuditRepository auditRepository;

    @Autowired
    private FailedTransactionRepository failedTransactionRepository;

    @Autowired
    @Qualifier("transactionExecutor")
    private ExecutorService transactionExecutor;

    // Application-level per-account lock map to guard against concurrent JVM threads
    private final ConcurrentHashMap<String, ReentrantLock> accountLocks = new ConcurrentHashMap<>();

    // Public API
    public CompletableFuture<TransactionResponse> processAsync(TransactionRequest request) {
        return CompletableFuture.supplyAsync(() -> process(request), transactionExecutor);
    }

    public List<CompletableFuture<TransactionResponse>> processBatch(List<TransactionRequest> requests) {
        return requests.stream()
            .map(this::processAsync)
            .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponse process(TransactionRequest request) {
        long startTime = System.currentTimeMillis();
        String txnId = request.getTransactionId();
        String sourceId = request.getSourceAccountId();

        LoggingUtil.logTransactionStart(txnId, sourceId, request.getType(), "amount=" + request.getAmount());

        // Idempotency Check
        Optional<Transaction> existing = transactionRepository.findByTransactionId(txnId);
        if (existing.isPresent()) {
            Transaction tx = existing.get();
            log.info("[IDEMPOTENT] txnId={} already processed with status={}", txnId, tx.getStatus());
            return buildResponse(tx, System.currentTimeMillis() - startTime, true);
        }

        // Validation 
        Transaction.TransactionType type;
        try {
            type = Transaction.TransactionType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidTransactionException("Invalid transaction type: " + request.getType(), txnId, sourceId);
        }

        if (type == Transaction.TransactionType.TRANSFER && (request.getDestinationAccountId() == null || request.getDestinationAccountId().isBlank())) {
            throw new InvalidTransactionException("Destination account required for TRANSFER", txnId, sourceId);
        }

        // Route to appropriate handler
        try {
            return switch (type) {
                case DEPOSIT -> processDeposit(request, startTime);
                case WITHDRAWAL -> processWithdrawal(request, startTime);
                case TRANSFER -> processTransfer(request, startTime);
            };
        } catch (InsufficientBalanceException | AccountNotFoundException | InvalidTransactionException ex) {
            recordFailure(txnId, sourceId, request.getAmount(), type.name(), ex.getClass().getSimpleName(), ex.getMessage(), ex);
            throw ex;
        } catch (Exception ex) {
            recordFailure(txnId, sourceId, request.getAmount(), type.name(), "SYSTEM_ERROR", ex.getMessage(), ex);
            throw new InvalidTransactionException("Transaction processing failed: " + ex.getMessage(), txnId, sourceId);
        }
    }

    // DEPOSIT
    @Transactional(isolation = Isolation.READ_COMMITTED)
    protected TransactionResponse processDeposit(TransactionRequest request, long startTime) {
        String txnId = request.getTransactionId();
        String accountId = request.getSourceAccountId();
        BigDecimal amount = request.getAmount();

        ReentrantLock lock = getAccountLock(accountId);
        lock.lock();
        try {
            Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId, txnId));

            validateAccountActive(account, txnId);

            account.setBalance(account.getBalance().add(amount));
            accountRepository.save(account);

            Transaction tx = saveTransaction(txnId, accountId, null, amount,
                Transaction.TransactionType.DEPOSIT, Transaction.TransactionStatus.SUCCESS, null);

            long duration = System.currentTimeMillis() - startTime;
            saveAudit(txnId, accountId, "DEPOSIT", "SUCCESS", duration, null);
            LoggingUtil.logTransactionSuccess(txnId, accountId, "DEPOSIT", duration);

            return buildResponse(tx, duration, false);
        } finally {
            lock.unlock();
        }
    }

    // WITHDRAWAL
    @Transactional(isolation = Isolation.READ_COMMITTED)
    protected TransactionResponse processWithdrawal(TransactionRequest request, long startTime) {
        String txnId = request.getTransactionId();
        String accountId = request.getSourceAccountId();
        BigDecimal amount = request.getAmount();

        ReentrantLock lock = getAccountLock(accountId);
        lock.lock();
        try {
            Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId, txnId));

            validateAccountActive(account, txnId);

            if (account.getBalance().compareTo(amount) < 0) {
                // Save rejected transaction record
                Transaction tx = saveTransaction(txnId, accountId, null, amount,
                    Transaction.TransactionType.WITHDRAWAL, Transaction.TransactionStatus.REJECTED,
                    "Insufficient balance. Available: " + account.getBalance() + ", Requested: " + amount);
                long duration = System.currentTimeMillis() - startTime;
                saveAudit(txnId, accountId, "WITHDRAWAL", "REJECTED", duration, "INSUFFICIENT_BALANCE");
                throw new InsufficientBalanceException(accountId, txnId,
                    "Insufficient balance. Available: " + account.getBalance() + ", Requested: " + amount);
            }

            account.setBalance(account.getBalance().subtract(amount));
            accountRepository.save(account);

            Transaction tx = saveTransaction(txnId, accountId, null, amount,
                Transaction.TransactionType.WITHDRAWAL, Transaction.TransactionStatus.SUCCESS, null);

            long duration = System.currentTimeMillis() - startTime;
            saveAudit(txnId, accountId, "WITHDRAWAL", "SUCCESS", duration, null);
            LoggingUtil.logTransactionSuccess(txnId, accountId, "WITHDRAWAL", duration);

            return buildResponse(tx, duration, false);
        } finally {
            lock.unlock();
        }
    }

    // TRANSFER  –  lock BOTH accounts in deterministic order (lower id first)
    @Transactional(isolation = Isolation.READ_COMMITTED)
    protected TransactionResponse processTransfer(TransactionRequest request, long startTime) {
        String txnId = request.getTransactionId();
        String sourceId = request.getSourceAccountId();
        String destId = request.getDestinationAccountId();
        if (destId == null || destId.isBlank()) {
            throw new InvalidTransactionException("Destination account ID is required", txnId, sourceId);
        }
        BigDecimal amount = request.getAmount();

        if (sourceId.equals(destId)) {
            throw new InvalidTransactionException("Source and destination accounts cannot be the same", txnId, sourceId);
        }

        // Deterministic lock order to prevent deadlocks
        String firstId = sourceId.compareTo(destId) < 0 ? sourceId : destId;
        String secondId = sourceId.compareTo(destId) < 0 ? destId : sourceId;

        ReentrantLock firstLock = getAccountLock(firstId);
        ReentrantLock secondLock = getAccountLock(secondId);

        LoggingUtil.logConcurrencyEvent(txnId, sourceId, "Acquiring locks in order: " + firstId + " -> " + secondId);

        firstLock.lock();
        try {
            secondLock.lock();
            try {
                Account source = accountRepository.findByIdWithLock(sourceId)
                    .orElseThrow(() -> new AccountNotFoundException(sourceId, txnId));
                Account dest = accountRepository.findByIdWithLock(destId)
                    .orElseThrow(() -> new AccountNotFoundException(destId, txnId));

                validateAccountActive(source, txnId);
                if (dest.getStatus() != Account.AccountStatus.ACTIVE) {
                    throw new InvalidTransactionException("Destination account is not active: " + destId, txnId, sourceId);
                }

                if (source.getBalance().compareTo(amount) < 0) {
                    Transaction tx = saveTransaction(txnId, sourceId, destId, amount,
                        Transaction.TransactionType.TRANSFER, Transaction.TransactionStatus.REJECTED,
                        "Insufficient balance. Available: " + source.getBalance() + ", Requested: " + amount);
                    long dur = System.currentTimeMillis() - startTime;
                    saveAudit(txnId, sourceId, "TRANSFER", "REJECTED", dur, "INSUFFICIENT_BALANCE");
                    throw new InsufficientBalanceException(sourceId, txnId,
                        "Insufficient balance. Available: " + source.getBalance() + ", Requested: " + amount);
                }

                source.setBalance(source.getBalance().subtract(amount));
                dest.setBalance(dest.getBalance().add(amount));
                accountRepository.save(source);
                accountRepository.save(dest);

                Transaction tx = saveTransaction(txnId, sourceId, destId, amount,
                    Transaction.TransactionType.TRANSFER, Transaction.TransactionStatus.SUCCESS, null);

                long duration = System.currentTimeMillis() - startTime;
                saveAudit(txnId, sourceId, "TRANSFER_DEBIT", "SUCCESS", duration, null);
                saveAudit(txnId, destId, "TRANSFER_CREDIT", "SUCCESS", duration, null);
                LoggingUtil.logTransactionSuccess(txnId, sourceId, "TRANSFER", duration);

                return buildResponse(tx, duration, false);
            } finally {
                secondLock.unlock();
            }
        } finally {
            firstLock.unlock();
        }
    }

    // Helpers
    private ReentrantLock getAccountLock(String accountId) {
        return accountLocks.computeIfAbsent(accountId, id -> new ReentrantLock(true));
    }

    private void validateAccountActive(Account account, String txnId) {
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new InvalidTransactionException(
                "Account " + account.getAccountId() + " is not active. Status: " + account.getStatus(),
                txnId, account.getAccountId());
        }
    }

    private Transaction saveTransaction(String txnId, String sourceId, String destId,
                                         BigDecimal amount, Transaction.TransactionType type,
                                         Transaction.TransactionStatus status, String reason) {
        Transaction tx = Transaction.builder()
            .transactionId(txnId)
            .sourceAccountId(sourceId)
            .destinationAccountId(destId)
            .amount(amount)
            .type(type)
            .status(status)
            .reason(reason)
            .processedAt(LocalDateTime.now())
            .build();
        return transactionRepository.save(tx);
    }

    private void saveAudit(String txnId, String accountId, String operation,
                           String result, long durationMs, String errorCategory) {
        TransactionAudit audit = TransactionAudit.builder()
            .transactionId(txnId)
            .accountId(accountId)
            .threadName(Thread.currentThread().getName())
            .operation(operation)
            .result(result)
            .durationMs(durationMs)
            .errorCategory(errorCategory)
            .build();
        auditRepository.save(audit);
    }

    private void recordFailure(String txnId, String accountId, BigDecimal amount,
                               String type, String errorCategory, String reason, Exception ex) {
        try {
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            FailedTransaction failed = FailedTransaction.builder()
                .transactionId(txnId)
                .errorCategory(errorCategory)
                .reason(reason)
                .accountId(accountId != null ? accountId : "UNKNOWN")
                .amount(amount != null ? amount : BigDecimal.ZERO)
                .type(type)
                .stackTrace(sw.toString().substring(0, Math.min(sw.toString().length(), 3900)))
                .build();
            failedTransactionRepository.save(failed);
        } catch (Exception saveEx) {
            log.error("Failed to record failure for txn={}: {}", txnId, saveEx.getMessage());
        }
    }

    private TransactionResponse buildResponse(Transaction tx, long durationMs, boolean duplicate) {
        return TransactionResponse.builder()
            .transactionId(tx.getTransactionId())
            .sourceAccountId(tx.getSourceAccountId())
            .destinationAccountId(tx.getDestinationAccountId())
            .amount(tx.getAmount())
            .type(tx.getType().name())
            .status(tx.getStatus().name())
            .reason(tx.getReason())
            .createdAt(tx.getCreatedAt())
            .processedAt(tx.getProcessedAt())
            .durationMs(durationMs)
            .threadName(Thread.currentThread().getName())
            .duplicate(duplicate)
            .build();
    }

    public Optional<Transaction> findByTransactionId(String txnId) {
        return transactionRepository.findByTransactionId(txnId);
    }

    public List<Transaction> getAccountHistory(String accountId) {
        return transactionRepository.findByAccountId(accountId);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByAccountId(String accountId) {
        return transactionRepository.findByAccountId(accountId).stream()
            .map(tx -> buildResponse(tx, 0L, false))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByCustomerId(Long customerId) {
        return transactionRepository.findByCustomerId(customerId).stream()
            .map(tx -> buildResponse(tx, 0L, false))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
            .map(tx -> buildResponse(tx, 0L, false))
            .toList();
    }
}
