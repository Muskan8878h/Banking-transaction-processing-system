package com.skybank.util;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TransactionIdGenerator {

    private static final AtomicLong counter = new AtomicLong(0);
    private static final String PREFIX = "TXN";

    private TransactionIdGenerator() {}

    public static String generate() {
        long timestamp = Instant.now().toEpochMilli();
        long seq = counter.incrementAndGet() % 100000;
        return String.format("%s-%d-%05d", PREFIX, timestamp, seq);
    }

    public static String generateWithPrefix(String prefix) {
        long timestamp = Instant.now().toEpochMilli();
        long seq = counter.incrementAndGet() % 100000;
        return String.format("%s-%d-%05d", prefix.toUpperCase(), timestamp, seq);
    }

    public static String generateUUID() {
        return PREFIX + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
}
