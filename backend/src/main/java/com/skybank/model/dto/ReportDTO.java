package com.skybank.model.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDTO {

    private String reportType;
    private List<AccountSummary> topAccounts;
    private List<FailureReasonSummary> failedByReason;
    private List<DailyTypeSummary> dailyByType;
    private List<ActiveAccountSummary> activeAccounts;
    private List<TransactionHistorySummary> customerHistory;
    private PerformanceResult performanceResult;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountSummary {
        private String accountId;
        private String customerName;
        private BigDecimal balance;
        private Long transactionCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailureReasonSummary {
        private String errorCategory;
        private String reason;
        private Long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyTypeSummary {
        private String date;
        private String type;
        private Long count;
        private BigDecimal totalAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActiveAccountSummary {
        private String accountId;
        private String customerName;
        private Long transactionCount;
        private BigDecimal balance;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionHistorySummary {
        private String transactionId;
        private String type;
        private String status;
        private BigDecimal amount;
        private String sourceAccountId;
        private String destinationAccountId;
        private String createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceResult {
        private int totalTransactions;
        private Map<Integer, ThreadResult> resultsByThreadCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ThreadResult {
        private int threadCount;
        private long totalTimeMs;
        private int successCount;
        private int failureCount;
        private double tps;
        private long dbBottlenecks;
    }
}
