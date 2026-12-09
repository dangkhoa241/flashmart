package com.khoa.flashmart.warmup;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StockRaceTest {

    @Test
    void hashMapOversells() throws InterruptedException {
        Map<String, Integer> stock = new HashMap<>();
        stock.put("concert", 100);

        AtomicInteger sold = new AtomicInteger();          // counts successful sales
        ExecutorService pool = Executors.newFixedThreadPool(100);
        CountDownLatch startGate = new CountDownLatch(1);  // makes all threads start together

        for (int i = 0; i < 1000; i++) {
            pool.submit(() -> {
                startGate.await();                          // wait for the starting signal
                Integer currentStock = stock.get("concert");
                if (currentStock != null && currentStock > 0) {
                    stock.put("concert", currentStock - 1);
                    sold.incrementAndGet(); // increment the sold count
                }
                return null;
            });
        }

        startGate.countDown();                              // GO! release all threads at once
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("Sold: " + sold.get() + " (should be 100)");
        System.out.println("Stock left: " + stock.get("concert"));
    }

    @Test
    void concurrentHashMapOversells() throws InterruptedException {
        Map<String, Integer> stock = new java.util.concurrent.ConcurrentHashMap<>();
        stock.put("concert", 100);

        AtomicInteger sold = new AtomicInteger();          // counts successful sales
        ExecutorService pool = Executors.newFixedThreadPool(100);
        CountDownLatch startGate = new CountDownLatch(1);  // makes all threads start together

        for (int i = 0; i < 1000; i++) {
            pool.submit(() -> {
                startGate.await();                          // wait for the starting signal
                Integer currentStock = stock.get("concert");
                if (currentStock != null && currentStock > 0) {
                    stock.put("concert", currentStock - 1);
                    sold.incrementAndGet(); // increment the sold count
                }
                return null;
            });
        }

        startGate.countDown();                              // GO! release all threads at once
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("Sold: " + sold.get() + " (should be 100)");
        System.out.println("Stock left: " + stock.get("concert"));
    }

    @Test
    void concurrentHashMapComputeIsCorrect() throws InterruptedException {
        Map<String, Integer> stock = new java.util.concurrent.ConcurrentHashMap<>();
        stock.put("concert", 100);

        AtomicInteger sold = new AtomicInteger();          // counts successful sales
        ExecutorService pool = Executors.newFixedThreadPool(100);
        CountDownLatch startGate = new CountDownLatch(1);  // makes all threads start together

        for (int i = 0; i < 1000; i++) {
            pool.submit(() -> {
                startGate.await();                          // wait for the starting signal
                stock.compute("concert", (key, value) -> {
                    if (value != null && value > 0) {
                        sold.incrementAndGet(); // increment the sold count
                        return value - 1;
                    } else {
                        return value;
                    }
                });
                return null;
            });
        }

        startGate.countDown();                              // GO! release all threads at once
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("Sold: " + sold.get() + " (should be 100)");
        System.out.println("Stock left: " + stock.get("concert"));
        assertEquals(100, sold.get());
    }
}