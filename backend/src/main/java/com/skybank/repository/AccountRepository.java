package com.skybank.repository;

import com.skybank.model.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountId = :accountId")
    Optional<Account> findByIdWithLock(@Param("accountId") String accountId);

    List<Account> findByCustomer_CustomerId(Long customerId);

    @Query("SELECT a FROM Account a JOIN a.customer c WHERE c.customerId = :customerId AND a.status = 'ACTIVE'")
    List<Account> findActiveAccountsByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT a FROM Account a JOIN FETCH a.customer ORDER BY a.balance DESC")
    List<Account> findAllOrderByBalanceDesc();

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.sourceAccountId = :accountId OR t.destinationAccountId = :accountId")
    Long countTransactionsByAccountId(@Param("accountId") String accountId);
}
