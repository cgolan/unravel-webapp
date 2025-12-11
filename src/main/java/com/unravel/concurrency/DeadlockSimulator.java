package com.unravel.concurrency;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.locks.ReentrantLock;

@Slf4j
public class DeadlockSimulator {

    private final ReentrantLock lock1 = new ReentrantLock();
    private final ReentrantLock lock2 = new ReentrantLock();

    public void method1() {
        lock1.lock();
        try {
            lock2.lock();
            try {
                log.info("method1: acquired lock1 and lock2");
            } finally {
                lock2.unlock();
            }
        } finally {
            lock1.unlock();
        }
    }

    public void method2() {
        lock1.lock();
        try {
            lock2.lock();
            try {
                log.info("method2: acquired lock1 and lock2");
            } finally {
                lock2.unlock();
            }
        } finally {
            lock1.unlock();
        }
    }

    public static void main(String[] args) {
        DeadlockSimulator avoider = new DeadlockSimulator();

        Thread t1 = new Thread(avoider::method1, "T1");
        Thread t2 = new Thread(avoider::method2, "T2");

        t1.start();
        t2.start();
    }
}
