
package com.bank.banking_system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_audit")
public class TransactionAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long auditId;

    @Column(name = "transaction_id", nullable = false)
    private String transactionId;

    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "result", nullable = false)
    private String result;

    @Column(name = "reason")
    private String reason;

    @Column(name = "thread_name")
    private String threadName;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // Creates an empty audit entity for persistence.
    public TransactionAudit() {
    }

    // Returns this audit record's database ID.
    public Long getAuditId() {
        return auditId;
    }

    // Returns the transaction ID associated with this audit record.
    public String getTransactionId() {
        return transactionId;
    }

    // Links this audit record to a transaction.
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    // Returns the account ID associated with this audit record.
    public Long getAccountId() {
        return accountId;
    }

    // Sets the account ID associated with this audit record.
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    // Returns the audited operation.
    public String getAction() {
        return action;
    }

    // Sets the audited operation.
    public void setAction(String action) {
        this.action = action;
    }

    // Returns the outcome of the audited operation.
    public String getResult() {
        return result;
    }

    // Sets the outcome of the audited operation.
    public void setResult(String result) {
        this.result = result;
    }

    // Returns the reason associated with the audit result.
    public String getReason() {
        return reason;
    }

    // Sets the reason associated with the audit result.
    public void setReason(String reason) {
        this.reason = reason;
    }

    // Returns the worker thread that handled the operation.
    public String getThreadName() {
        return threadName;
    }

    // Records the worker thread handling the operation.
    public void setThreadName(String threadName) {
        this.threadName = threadName;
    }

    // Returns when this audit record was created.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
