package com.unravel.concurrency;

import com.unravel.enums.Priority;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Vector;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PriorityLogProcessorTest {

    @Test
    void shouldProcessCriticalTaskBeforeLowTask() throws Exception {
        List<String> tasks = new Vector<>();

        try (PriorityLogProcessor processor = new PriorityLogProcessor(2)) {
            processor.submit(Priority.LOW, () -> tasks.add("LOW-1"));
            processor.submit(Priority.CRITICAL, () -> tasks.add("CRITICAL-1"));
            processor.submit(Priority.LOW, () -> tasks.add("LOW-2"));

            TimeUnit.SECONDS.sleep(1);
        }

        assertFalse(tasks.isEmpty());
        int criticalTask = tasks.indexOf("CRITICAL-1");
        int lowTask = tasks.indexOf("LOW-2");

        assertTrue(criticalTask != -1);
        assertTrue(lowTask != -1);
        assertTrue(criticalTask < lowTask);
    }
}
