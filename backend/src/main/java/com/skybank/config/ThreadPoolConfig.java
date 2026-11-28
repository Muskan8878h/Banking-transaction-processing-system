package com.skybank.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;

@Configuration
public class ThreadPoolConfig {

    @Value("${app.thread-pool.core-size:10}")
    private int coreSize;

    @Value("${app.thread-pool.max-size:20}")
    private int maxSize;

    @Value("${app.thread-pool.queue-capacity:1000}")
    private int queueCapacity;

    @Bean(name = "transactionExecutor", destroyMethod = "shutdown")
    public ExecutorService transactionExecutor() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
            coreSize,
            maxSize,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(queueCapacity),
            new ThreadFactory() {
                private int count = 0;
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "txn-worker-" + (++count));
                    t.setDaemon(false);
                    return t;
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
        executor.allowCoreThreadTimeOut(false);
        return executor;
    }

    @Bean(name = "performanceTestExecutor", destroyMethod = "shutdown")
    public ExecutorService performanceTestExecutor() {
        return Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r);
            t.setName("perf-test-" + t.getId());
            t.setDaemon(true);
            return t;
        });
    }
}
