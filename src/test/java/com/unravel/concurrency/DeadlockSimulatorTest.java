package com.unravel.concurrency;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DeadlockSimulatorTest {

    @Test
    void shouldNotGenerateDeadlockWhileAquiringLocks() throws Exception {
        DeadlockSimulator simulator = new DeadlockSimulator();
        CountDownLatch latch = new CountDownLatch(2);

        Instant start = Instant.now();

        Thread t1 = new Thread(() -> {
            simulator.method1();
            latch.countDown();
        });
        Thread t2 = new Thread(() -> {
            simulator.method2();
            latch.countDown();
        });

        t1.start();
        t2.start();

        boolean finished = latch.await(3, TimeUnit.SECONDS);
        Instant end = Instant.now();

        assertTrue(finished, "Threads should finish without deadlock");
        assertTrue(Duration.between(start, end).getSeconds() < 3);
    }
}
