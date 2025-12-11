package com.unravel.concurrency;

import com.unravel.enums.Priority;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public final class PriorityLogProcessor implements AutoCloseable {

    private static final AtomicLong SEQUENCE = new AtomicLong(0L);

    private final PriorityBlockingQueue<PrioritizedTask> queue =
            new PriorityBlockingQueue<>();

    private final ExecutorService workers;
    private volatile boolean isRunning = true;

    public PriorityLogProcessor(int workerThreads) {
        this.workers = Executors.newFixedThreadPool(workerThreads);
        for (int i = 0; i < workerThreads; i++) {
            workers.submit(this::workerLoop);
        }
    }

    public void submit(Priority priority, Runnable task) {
        long sequence = SEQUENCE.getAndIncrement();
        queue.offer(new PrioritizedTask(priority, task, sequence));
    }

    private void workerLoop() {
        try {
            while (isRunning && !Thread.currentThread().isInterrupted()) {
                PrioritizedTask task = queue.take(); // blocks if empty
                task.run();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        isRunning = false;
        workers.shutdownNow();
    }

    public static final class PrioritizedTask implements Runnable, Comparable<PrioritizedTask> {
        private final Priority priority;
        private final Runnable task;
        private final long sequence;

        public PrioritizedTask(Priority priority, Runnable task, long sequence) {
            this.priority = priority;
            this.task = task;
            this.sequence = sequence;
        }

        @Override
        public void run() {
            task.run();
        }

        @Override
        public int compareTo(PrioritizedTask task) {
            int priorityWeight = Integer.compare(task.priority.getWeight(), this.priority.getWeight());
            if (priorityWeight != 0) {
                return priorityWeight;
            }
            return Long.compare(this.sequence, task.sequence);
        }
    }
}
