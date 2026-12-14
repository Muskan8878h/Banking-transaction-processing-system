
package com.bank.banking_system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "failed_transactions")
public class FailedTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "failure_id")
    private Long failureId;

    @Column(name = "transaction_id", nullable = false, unique = true)
    private String transactionId;

    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "failure_category", nullable = false)
    private String failureCategory;

    @Column(name = "failure_reason", nullable = false)
    private String failureReason;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // Creates an empty failed-transaction entity for persistence.
    public FailedTransaction() {
    }

    // Returns this failure record's database ID.
    public Long getFailureId() {
        return failureId;
    }

    // Returns the transaction ID linked to this failure.
    public String getTransactionId() {
        return transactionId;
    }

    // Links this failure record to a transaction.
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    // Returns the account ID involved in the failure.
    public Long getAccountId() {
        return accountId;
    }

    // Sets the account ID involved in the failure.
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    // Returns the operation category for this failure.
    public String getFailureCategory() {
        return failureCategory;
    }

    // Sets the operation category for this failure.
    public void setFailureCategory(String failureCategory) {
        this.failureCategory = failureCategory;
    }

    // Returns the reason this transaction failed.
    public String getFailureReason() {
        return failureReason;
    }

    // Sets the reason this transaction failed.
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    // Returns when this failure record was created.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
