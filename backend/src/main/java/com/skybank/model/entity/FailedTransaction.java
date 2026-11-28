package com.skybank.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "failed_transactions", indexes = {
    @Index(name = "idx_failed_txn_id", columnList = "transactionId"),
    @Index(name = "idx_failed_account_id", columnList = "accountId"),
    @Index(name = "idx_failed_category", columnList = "errorCategory")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FailedTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String transactionId;

    @Column(nullable = false)
    private String errorCategory;

    @Column(length = 1000)
    private String reason;

    @Column(nullable = false)
    private String accountId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private LocalDateTime failedAt;

    @Column(length = 4000)
    private String stackTrace;

    @PrePersist
    public void prePersist() {
        this.failedAt = LocalDateTime.now();
    }
}
