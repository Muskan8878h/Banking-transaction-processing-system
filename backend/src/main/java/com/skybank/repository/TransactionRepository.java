package com.skybank.repository;

import com.skybank.model.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionId(String transactionId);

    boolean existsByTransactionId(String transactionId);

    @Query("SELECT t FROM Transaction t WHERE t.sourceAccountId = :accountId OR t.destinationAccountId = :accountId ORDER BY t.createdAt DESC")
    List<Transaction> findByAccountId(@Param("accountId") String accountId);

    @Query("SELECT t.type, COUNT(t), SUM(t.amount) FROM Transaction t WHERE t.status = 'SUCCESS' AND DATE(t.createdAt) = DATE(:date) GROUP BY t.type")
    List<Object[]> findDailySummaryByType(@Param("date") LocalDateTime date);

    @Query("SELECT t.type, DATE(t.createdAt), COUNT(t), SUM(t.amount) FROM Transaction t WHERE t.status = 'SUCCESS' GROUP BY t.type, DATE(t.createdAt) ORDER BY DATE(t.createdAt) DESC")
    List<Object[]> findDailySummaryByTypeAll();

    @Query("SELECT t FROM Transaction t WHERE (t.sourceAccountId = :accountId OR t.destinationAccountId = :accountId) AND t.createdAt BETWEEN :start AND :end ORDER BY t.createdAt DESC")
    List<Transaction> findByAccountIdAndDateRange(
        @Param("accountId") String accountId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );

    @Query("SELECT t FROM Transaction t JOIN Customer c ON (t.sourceAccountId IN (SELECT a.accountId FROM Account a WHERE a.customer.customerId = :customerId)) ORDER BY t.createdAt DESC")
    List<Transaction> findByCustomerId(@Param("customerId") Long customerId);
}
