
package com.bank.banking_system.repository;

import com.bank.banking_system.entity.FailedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FailedTransactionRepository
        extends JpaRepository<FailedTransaction, Long> {

    // Finds failed transactions in a given operation category.
    List<FailedTransaction> findByFailureCategory(String failureCategory);

    // Lists failed transactions from newest to oldest.
    List<FailedTransaction> findAllByOrderByCreatedAtDesc();
}
