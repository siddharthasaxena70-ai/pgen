package com.mgtech.check;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class AsyncProcessing {

    @FunctionalInterface
    interface SleepOperation {
        void sleep() throws InterruptedException;
    }

    // Simulate a time-consuming operation
    public static int processData(int data) {
        return processData(data, () -> Thread.sleep(10));
    }

    static int processData(int data, SleepOperation sleepOperation) {
        try {
            sleepOperation.sleep();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return data * 2;
    }

    public static List<Integer> processSequentially(List<Integer> dataSet) {
        return dataSet.stream()
                .map(AsyncProcessing::processData)
                .collect(Collectors.toList());
    }

    public static List<Integer> processAsynchronously(List<Integer> dataSet) {
        List<CompletableFuture<Integer>> futures = dataSet.stream()
                .map(data -> CompletableFuture.supplyAsync(() -> processData(data)))
                .collect(Collectors.toList());

        return futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
    }

    public static void main(String[] args) {
        List<Integer> dataSet = IntStream.range(0, 20).boxed().collect(Collectors.toList());

        List<Integer> resultSequential = processSequentially(dataSet);
        List<Integer> resultAsync = processAsynchronously(dataSet);

        System.out.println("Sequential Result: " + resultSequential);
        System.out.println("Asynchronous Result: " + resultAsync);
    }
}