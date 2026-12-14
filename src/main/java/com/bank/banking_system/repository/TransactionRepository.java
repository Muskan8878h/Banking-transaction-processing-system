
package com.bank.banking_system.repository;

import com.bank.banking_system.entity.BankTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface TransactionRepository
        extends JpaRepository<BankTransaction, String> {

    // Account-wise transaction history
    List<BankTransaction> findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
            Long sourceAccountId,
            Long destinationAccountId
    );

    // Filter by transaction type
    List<BankTransaction> findByTransactionTypeOrderByCreatedAtDesc(
            String transactionType
    );

    // Filter by transaction status
    List<BankTransaction> findByStatusOrderByCreatedAtDesc(
            String status
    );

    // Filter by type and status
    List<BankTransaction> findByTransactionTypeAndStatusOrderByCreatedAtDesc(
            String transactionType,
            String status
    );

    // Filter transactions between two dates
    List<BankTransaction> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // Pages transactions involving a source or destination account.
    Page<BankTransaction> findBySourceAccountIdOrDestinationAccountId(
            Long sourceAccountId,
            Long destinationAccountId,
            Pageable pageable
    );

    // Pages transactions involving any of the supplied account IDs.
    Page<BankTransaction> findBySourceAccountIdInOrDestinationAccountIdIn(
            Collection<Long> sourceAccountIds,
            Collection<Long> destinationAccountIds,
            Pageable pageable
    );
}
