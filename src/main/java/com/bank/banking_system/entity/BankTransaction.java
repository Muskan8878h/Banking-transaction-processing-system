
package com.bank.banking_system.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class BankTransaction {

    @Id
    @Column(name = "transaction_id", length = 50)
    private String transactionId;

    @Column(name = "source_account_id")
    private Long sourceAccountId;

    @Column(name = "destination_account_id")
    private Long destinationAccountId;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "transaction_type", nullable = false)
    private String transactionType;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "channel")
    private String channel;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    // Creates an empty transaction entity for persistence.
    public BankTransaction() {
    }

    // Returns this transaction's unique ID.
    public String getTransactionId() {
        return transactionId;
    }

    // Sets this transaction's unique ID.
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    // Returns the source account ID.
    public Long getSourceAccountId() {
        return sourceAccountId;
    }

    // Sets the source account ID.
    public void setSourceAccountId(Long sourceAccountId) {
        this.sourceAccountId = sourceAccountId;
    }

    // Returns the destination account ID.
    public Long getDestinationAccountId() {
        return destinationAccountId;
    }

    // Sets the destination account ID.
    public void setDestinationAccountId(Long destinationAccountId) {
        this.destinationAccountId = destinationAccountId;
    }

    // Returns the transaction amount.
    public BigDecimal getAmount() {
        return amount;
    }

    // Sets the transaction amount.
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    // Returns the transaction operation type.
    public String getTransactionType() {
        return transactionType;
    }

    // Sets the transaction operation type.
    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    // Returns the transaction status.
    public String getStatus() {
        return status;
    }

    // Sets the transaction status.
    public void setStatus(String status) {
        this.status = status;
    }

    // Returns the recorded failure reason, if any.
    public String getFailureReason() {
        return failureReason;
    }

    // Sets the recorded failure reason.
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    // Returns the channel used for this transaction.
    public String getChannel() {
        return channel;
    }

    // Sets the channel used for this transaction.
    public void setChannel(String channel) {
        this.channel = channel;
    }

    // Returns when this transaction record was created.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Returns when this transaction was processed.
    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    // Sets when this transaction was processed.
    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
