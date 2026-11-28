package com.skybank.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_audits", indexes = {
    @Index(name = "idx_audit_txn_id", columnList = "transactionId"),
    @Index(name = "idx_audit_account_id", columnList = "accountId")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String transactionId;

    @Column(nullable = false)
    private String accountId;

    @Column(nullable = false)
    private String threadName;

    @Column(nullable = false)
    private String operation;

    @Column(nullable = false)
    private String result;

    private Long durationMs;

    private String errorCategory;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    public void prePersist() {
        this.timestamp = LocalDateTime.now();
    }
}
