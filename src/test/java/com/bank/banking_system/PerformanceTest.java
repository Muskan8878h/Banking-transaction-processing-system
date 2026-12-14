
package com.bank.banking_system;

import com.bank.banking_system.entity.Account;
import com.bank.banking_system.service.AccountService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.*;

@SpringBootTest(properties = {
    "spring.jpa.show-sql=false",
    "spring.jpa.properties.hibernate.format_sql=false",
    "logging.level.com.bank.banking_system.service.AccountService=WARN"
})
@EnabledIfSystemProperty(named = "runPerformance", matches = "true")
class PerformanceTest {

    @Autowired
    private AccountService accountService;

    private static final int TOTAL_TRANSACTIONS = 50000;

    @Test
    void runPerformanceTest() throws Exception {

        int[] threadCounts = {1, 5, 10, 20};

        System.out.println(
                "\n| Worker threads | Transactions | Successful | Failed | "
                        + "Duration (s) | Throughput (tx/s) |"
        );
        System.out.println("|---:|---:|---:|---:|---:|---:|");

        for (int threadCount : threadCounts) {

            System.out.println(runTest(threadCount));
        }
    }

    private String runTest(int threadCount) throws Exception {

        // Create one separate account for each worker thread.
        List<Long> accountIds = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {

            Account account = accountService.createAccount(
                    1L,
                    "SAVINGS",
                    BigDecimal.ZERO
            );

            accountIds.add(account.getAccountId());
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<long[]>> futures = new ArrayList<>();

        long startTime = System.nanoTime();

        try {

            for (int worker = 0; worker < threadCount; worker++) {

                final int workerId = worker;

                Future<long[]> future = executor.submit(() -> {

                    long successful = 0;
                    long failed = 0;

                    ready.countDown();
                    start.await();

                    Long accountId = accountIds.get(workerId);

                    for (int i = workerId;
                         i < TOTAL_TRANSACTIONS;
                         i += threadCount) {

                        String transactionId =
                                "PERF-" + UUID.randomUUID();

                        try {

                            accountService.deposit(
                                    accountId,
                                    new BigDecimal("10.00"),
                                    transactionId
                            );

                            successful++;

                        } catch (Exception ex) {

                            failed++;
                        }
                    }

                    return new long[]{successful, failed};
                });

                futures.add(future);
            }

            // Wait until all workers are ready.
            ready.await();

            // Start all workers together.
            startTime = System.nanoTime();
            start.countDown();

            long totalSuccessful = 0;
            long totalFailed = 0;

            for (Future<long[]> future : futures) {

                long[] result = future.get();

                totalSuccessful += result[0];
                totalFailed += result[1];
            }

            long endTime = System.nanoTime();

            double totalSeconds =
                    (endTime - startTime) / 1_000_000_000.0;

            double tps = totalSuccessful / totalSeconds;

            return String.format(
                    Locale.ROOT,
                    "| %d | %,d | %,d | %,d | %.2f | %.2f |",
                    threadCount,
                    TOTAL_TRANSACTIONS,
                    totalSuccessful,
                    totalFailed,
                    totalSeconds,
                    tps
            );

        } finally {

            executor.shutdownNow();
        }
    }
}
