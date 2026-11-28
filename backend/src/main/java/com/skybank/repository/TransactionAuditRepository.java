package com.skybank.repository;

import com.skybank.model.entity.TransactionAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionAuditRepository extends JpaRepository<TransactionAudit, Long> {

    List<TransactionAudit> findByTransactionId(String transactionId);

    List<TransactionAudit> findByAccountId(String accountId);

    @Query("SELECT a FROM TransactionAudit a WHERE a.result = 'FAILED' ORDER BY a.timestamp DESC")
    List<TransactionAudit> findAllFailedAudits();

    @Query("SELECT a.errorCategory, COUNT(a) FROM TransactionAudit a WHERE a.errorCategory IS NOT NULL GROUP BY a.errorCategory ORDER BY COUNT(a) DESC")
    List<Object[]> findErrorCategoryStats();
}
