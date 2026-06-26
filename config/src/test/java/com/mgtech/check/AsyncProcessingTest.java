package com.mgtech.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.Test;

class AsyncProcessingTest {

    @Test
    void processDataShouldDoubleInput() {
        new AsyncProcessing();
        assertEquals(20, AsyncProcessing.processData(10));
        assertEquals(0, AsyncProcessing.processData(0));
    }

    @Test
    void processDataShouldHandleInterruptions() {
        Thread.interrupted();
        assertEquals(20, AsyncProcessing.processData(10, () -> {
            throw new InterruptedException("stop");
        }));
        assertTrue(Thread.currentThread().isInterrupted());
        Thread.interrupted();
    }

    @Test
    void processSequentiallyShouldTransformAllValues() {
        List<Integer> input = List.of(1, 2, 3);

        List<Integer> result = AsyncProcessing.processSequentially(input);

        assertIterableEquals(List.of(2, 4, 6), result);
    }

    @Test
    void processAsynchronouslyShouldTransformAllValues() {
        List<Integer> input = List.of(1, 2, 3);

        List<Integer> result = AsyncProcessing.processAsynchronously(input);

        assertIterableEquals(List.of(2, 4, 6), result);
    }

    @Test
    void mainShouldExecuteProcessingPipeline() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(output));
            AsyncProcessing.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String consoleOutput = output.toString();
        assertEquals(true, consoleOutput.contains("Sequential Result:"));
        assertEquals(true, consoleOutput.contains("Asynchronous Result:"));
    }
}
