package com.mgtech.check;

import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.List;

public class ReactiveErrorHandling {

    // Simulated processing function
    private static String processInput(String input) {
        if ("fail".equals(input)) {
            throw new RuntimeException("Processing failed for: " + input);
        }
        return "Processed: " + input;
    }

    public static void main(String[] args) {
        List<String> inputs = Arrays.asList("input1", "fail", "input3");

        // Reactive stream with error handling
        Flux.fromIterable(inputs)
            .map(input -> {
                try {
                    return processInput(input);
                } catch (RuntimeException ex) {
                    // Log the error
                    System.err.println("Error occurred: " + ex.getMessage());
                    // Return a fallback value
                    return "Fallback for: " + input;
                }
            })
            .subscribe(
                output -> System.out.println("Output: " + output),
                error -> System.err.println("Unhandled error: " + error.getMessage()),
                () -> System.out.println("Processing complete.")
            );

        // More structured error handling using onErrorResume
        Flux.fromIterable(inputs)
            .flatMap(input ->
                Flux.just(input)
                    .map(ReactiveErrorHandling::processInput)
                    .onErrorResume(ex -> {
                        // Log the error and return a fallback
                        System.err.println("Error in processing: " + ex.getMessage());
                        return Flux.just("Error fallback for: " + input);
                    })
            )
            .subscribe(
                output -> System.out.println("Processed Output: " + output),
                error -> System.err.println("Global error handler: " + error.getMessage()),
                () -> System.out.println("Overall processing complete.")
            );
    }
}
