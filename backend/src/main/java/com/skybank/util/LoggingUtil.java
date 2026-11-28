package com.skybank.util;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class LoggingUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private LoggingUtil() {}

    public static void setMDC(String transactionId, String accountId, String operation) {
        MDC.put("transactionId", transactionId != null ? transactionId : "N/A");
        MDC.put("accountId", accountId != null ? accountId : "N/A");
        MDC.put("operation", operation != null ? operation : "N/A");
        MDC.put("thread", Thread.currentThread().getName());
    }

    public static void clearMDC() {
        MDC.remove("transactionId");
        MDC.remove("accountId");
        MDC.remove("operation");
        MDC.remove("thread");
    }

    public static void logTransactionStart(String txnId, String accountId, String operation, String details) {
        setMDC(txnId, accountId, operation);
        log.info("[START] txnId={} account={} op={} thread={} time={} details={}",
            txnId, accountId, operation, Thread.currentThread().getName(),
            LocalDateTime.now().format(FORMATTER), details);
    }

    public static void logTransactionSuccess(String txnId, String accountId, String operation, long durationMs) {
        log.info("[SUCCESS] txnId={} account={} op={} thread={} durationMs={} time={}",
            txnId, accountId, operation, Thread.currentThread().getName(),
            durationMs, LocalDateTime.now().format(FORMATTER));
        clearMDC();
    }

    public static void logTransactionFailure(String txnId, String accountId, String operation,
                                              String errorCategory, String reason, long durationMs) {
        log.error("[FAILED] txnId={} account={} op={} thread={} errorCategory={} reason={} durationMs={} time={}",
            txnId, accountId, operation, Thread.currentThread().getName(),
            errorCategory, reason, durationMs, LocalDateTime.now().format(FORMATTER));
        clearMDC();
    }

    public static void logConcurrencyEvent(String txnId, String accountId, String event) {
        log.debug("[CONCURRENCY] txnId={} account={} thread={} event={} time={}",
            txnId, accountId, Thread.currentThread().getName(), event,
            LocalDateTime.now().format(FORMATTER));
    }

    public static void logPerformance(int threadCount, long totalTimeMs, int success, int failed, double tps) {
        log.info("[PERF] threads={} totalTimeMs={} success={} failed={} TPS={:.2f}",
            threadCount, totalTimeMs, success, failed, tps);
    }
}
