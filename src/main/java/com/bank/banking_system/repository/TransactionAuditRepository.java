
package com.bank.banking_system.repository;

import com.bank.banking_system.entity.TransactionAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionAuditRepository
        extends JpaRepository<TransactionAudit, Long> {

    // Finds audit records for a transaction.
    List<TransactionAudit> findByTransactionId(String transactionId);

    // Lists an account's audit records from newest to oldest.
    List<TransactionAudit> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}
