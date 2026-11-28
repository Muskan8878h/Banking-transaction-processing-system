package com.skybank;

import com.skybank.util.TransactionIdGenerator;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class TransactionIdGeneratorTest {

    @Test
    void generate_ReturnsNonNullId() {
        String id = TransactionIdGenerator.generate();
        assertNotNull(id);
        assertTrue(id.startsWith("TXN-"));
    }

    @Test
    void generate_IdsAreUnique_Sequential() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            ids.add(TransactionIdGenerator.generate());
        }
        // All 100 IDs should be unique
        assertEquals(100, ids.size());
    }

    @Test
    void generate_IdsAreUnique_Concurrent() throws InterruptedException {
        int threadCount = 10;
        int idsPerThread = 100;
        Set<String> ids = ConcurrentHashMap.newKeySet();
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            pool.submit(() -> {
                for (int j = 0; j < idsPerThread; j++) {
                    ids.add(TransactionIdGenerator.generate());
                }
                latch.countDown();
            });
        }

        latch.await();
        pool.shutdown();

        // All 1000 IDs should be unique
        assertEquals(threadCount * idsPerThread, ids.size());
    }

    @Test
    void generateWithPrefix_UsesCorrectPrefix() {
        String id = TransactionIdGenerator.generateWithPrefix("DEP");
        assertTrue(id.startsWith("DEP-"));
    }

    @Test
    void generateUUID_StartsWithTXN() {
        String id = TransactionIdGenerator.generateUUID();
        assertTrue(id.startsWith("TXN-"));
        assertTrue(id.length() > 5);
    }
}
