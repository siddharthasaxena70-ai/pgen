package com.mgtech.check;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class AsyncProcessing {

    // Simulate a time-consuming operation
    private static int processData(int data) {
        try {
            Thread.sleep(1000); // Simulate 1 second delay
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return data * 2;
    }

    public static void main(String[] args) {
        List<Integer> dataSet = IntStream.range(0, 1000).boxed().collect(Collectors.toList());

        // Sequential processing using map
        List<Integer> resultSequential = dataSet.stream()
                .map(AsyncProcessing::processData)
                .collect(Collectors.toList());

        // Asynchronous processing using mapAsync
        List<CompletableFuture<Integer>> futures = dataSet.stream()
                .mapAsync(data -> CompletableFuture.supplyAsync(() -> processData(data)))
                .collect(Collectors.toList());

        // Get the results from the futures
        List<Integer> resultAsync = futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());

        // Print the results
        System.out.println("Sequential Result: " + resultSequential);
        System.out.println("Asynchronous Result: " + resultAsync);
    }
}