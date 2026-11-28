package com.skybank.repository;

import com.skybank.model.entity.FailedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FailedTransactionRepository extends JpaRepository<FailedTransaction, Long> {

    List<FailedTransaction> findByAccountId(String accountId);

    List<FailedTransaction> findByErrorCategory(String errorCategory);

    @Query("SELECT f.errorCategory, COUNT(f), COUNT(DISTINCT f.accountId) FROM FailedTransaction f GROUP BY f.errorCategory ORDER BY COUNT(f) DESC")
    List<Object[]> findFailureSummaryByCategory();

    @Query("SELECT f.reason, COUNT(f) FROM FailedTransaction f GROUP BY f.reason ORDER BY COUNT(f) DESC")
    List<Object[]> findFailureSummaryByReason();
}
