package com.mgtech.check;
import java.time.Duration;
import java.util.Random;

import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

public class HighThroughputDataProcessor {

    public static void main(String[] args) {
        // Simulate a source of real-time data
        Flux<Double> dataSource = Flux.interval(Duration.ofMillis(10))
                                     .map(i -> new Random().nextDouble() * 100)
                                     .take(100);

        // Process the data in a pipeline
        Flux<Double> processedData = dataSource
                .parallel() // Process data concurrently
                .runOn(Schedulers.parallel())
                .map(HighThroughputDataProcessor::processMathInsight) // Apply mathematical operation
                .sequential() // Combine results
                .runOn(Schedulers.single())
                .subscribe(System.out::println);
    }

    private static double processMathInsight(Double data) {
        // Simulate a mathematical operation - calculating square
        return data * data;
    }
}