package com.unravel.concurrency;

import com.unravel.enums.Priority;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LogProcessingApp {
    public static void main(String[] args) throws Exception {
        try (PriorityLogProcessor processor = new PriorityLogProcessor(4)) {
            processor.submit(Priority.LOW, () -> log.info("LOW"));
            processor.submit(Priority.MEDIUM, () -> log.info("Medium"));
            processor.submit(Priority.HIGH, () -> log.warn("HIGH"));
            processor.submit(Priority.CRITICAL, () -> log.error("CRITICAL"));
            Thread.sleep(1000);
        }
    }
}
