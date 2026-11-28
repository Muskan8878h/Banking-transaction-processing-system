package com.skybank.service;

import com.skybank.model.dto.ReportDTO;
import com.skybank.model.dto.TransactionRequest;
import com.skybank.model.entity.Account;
import com.skybank.repository.AccountRepository;
import com.skybank.util.TransactionIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class PerformanceTestService {

    private final TransactionService transactionService;
    private final AccountRepository accountRepository;

    private static final int DEFAULT_TOTAL_TRANSACTIONS = 50000;
    private static final int[] THREAD_COUNTS = {1, 5, 10, 20};

    public ReportDTO.PerformanceResult runPerformanceTest() {
        return runPerformanceTest(DEFAULT_TOTAL_TRANSACTIONS);
    }

    public ReportDTO.PerformanceResult runPerformanceTest(int totalTransactions) {
        int effectiveTotal = Math.max(1, Math.min(totalTransactions, 100000));
        log.info("[PERF-TEST] Starting performance test with {} transactions", effectiveTotal);

        List<Account> activeAccounts = accountRepository.findAll().stream()
            .filter(a -> a.getStatus() == Account.AccountStatus.ACTIVE)
            .limit(10)
            .toList();

        if (activeAccounts.size() < 2) {
            throw new RuntimeException("Need at least 2 active accounts for performance test");
        }

        Map<Integer, ReportDTO.ThreadResult> resultsByThread = new LinkedHashMap<>();

        for (int threadCount : THREAD_COUNTS) {
            ReportDTO.ThreadResult result = runWithThreadCount(threadCount, effectiveTotal, activeAccounts);
            resultsByThread.put(threadCount, result);
            log.info("[PERF-TEST] threads={} totalTimeMs={} success={} failed={} TPS={}",
                threadCount, result.getTotalTimeMs(), result.getSuccessCount(),
                result.getFailureCount(), String.format("%.2f", result.getTps()));
        }

        return ReportDTO.PerformanceResult.builder()
            .totalTransactions(effectiveTotal)
            .resultsByThreadCount(resultsByThread)
            .build();
    }

    private ReportDTO.ThreadResult runWithThreadCount(int threadCount, int totalTransactions, List<Account> accounts) {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        AtomicLong bottlenecks = new AtomicLong(0);

        int basePerThread = totalTransactions / threadCount;
        int remainder = totalTransactions % threadCount;
        List<Future<?>> futures = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        for (int t = 0; t < threadCount; t++) {
            final int txnForThisThread = basePerThread + (t < remainder ? 1 : 0);
            if (txnForThisThread == 0) {
                continue;
            }
            futures.add(executor.submit(() -> {
                ThreadLocalRandom rng = ThreadLocalRandom.current();
                int accountCount = accounts.size();
                for (int i = 0; i < txnForThisThread; i++) {
                    Account src = accounts.get(rng.nextInt(accountCount));
                    Account dst = accounts.get(rng.nextInt(accountCount));

                    String txnId = TransactionIdGenerator.generate();
                    int pick = rng.nextInt(3);
                    String type = pick == 0 ? "DEPOSIT" : (pick == 1 ? "WITHDRAWAL" : "TRANSFER");
                    if ("TRANSFER".equals(type) && src.getAccountId().equals(dst.getAccountId())) {
                        type = "DEPOSIT";
                    }
                    BigDecimal amount = BigDecimal.valueOf(1 + rng.nextInt(50));

                    TransactionRequest req = TransactionRequest.builder()
                        .transactionId(txnId)
                        .sourceAccountId(src.getAccountId())
                        .destinationAccountId("TRANSFER".equals(type) ? dst.getAccountId() : null)
                        .amount(amount)
                        .type(type)
                        .build();

                    try {
                        long txnStart = System.currentTimeMillis();
                        transactionService.process(req);
                        successCount.incrementAndGet();
                        long txnTime = System.currentTimeMillis() - txnStart;
                        if (txnTime > 500) {
                            bottlenecks.incrementAndGet();
                        }
                    } catch (Exception e) {
                        failureCount.incrementAndGet();
                    }
                }
            }));
        }

        for (Future<?> f : futures) {
            try {
                f.get(300, TimeUnit.SECONDS);
            } catch (Exception e) {
                failureCount.incrementAndGet();
            }
        }

        executor.shutdown();

        long totalTime = Math.max(1L, System.currentTimeMillis() - startTime);
        double tps = (successCount.get() * 1000.0) / totalTime;

        return ReportDTO.ThreadResult.builder()
            .threadCount(threadCount)
            .totalTimeMs(totalTime)
            .successCount(successCount.get())
            .failureCount(failureCount.get())
            .tps(tps)
            .dbBottlenecks(bottlenecks.get())
            .build();
    }
}
