
package com.bank.banking_system.service;

import com.bank.banking_system.entity.TransactionAudit;
import com.bank.banking_system.repository.TransactionAuditRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionAuditService {

    private final TransactionAuditRepository auditRepository;

    // Connects audit operations to audit record persistence.
    public TransactionAuditService(
            TransactionAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    // Creates and stores an audit record for a transaction operation.
    public TransactionAudit saveAudit(
            String transactionId,
            Long accountId,
            String action,
            String result,
            String reason) {

        TransactionAudit audit = new TransactionAudit();

        audit.setTransactionId(transactionId);
        audit.setAccountId(accountId);
        audit.setAction(action);
        audit.setResult(result);
        audit.setReason(reason);
        audit.setThreadName(Thread.currentThread().getName());

        return auditRepository.save(audit);
    }

    // Returns all audit records.
    public List<TransactionAudit> getAllAudits() {
        return auditRepository.findAll();
    }

    // Returns a validated page of audit records, newest first.
    public Page<TransactionAudit> getAuditPage(int page, int size) {
        if (page < 0 || size <= 0 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be 0 or greater and size must be between 1 and 100.");
        }
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "auditId")));
        return auditRepository.findAll(pageable);
    }

    // Returns audit records for an account, newest first.
    public List<TransactionAudit> getAccountAudits(Long accountId) {
        return auditRepository
                .findByAccountIdOrderByCreatedAtDesc(accountId);
    }
}
