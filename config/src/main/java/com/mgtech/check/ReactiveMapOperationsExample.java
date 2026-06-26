package com.mgtech.check;
import reactor.core.publisher.Flux;

public class ReactiveMapOperationsExample {

    public static void main(String[] args) {
        // Create a Flux of names (String)
        Flux<String> names = Flux.just("Alice", "Bob", "Charlie", "David");

        // Use the map operator to transform the names to uppercase
        Flux<String> upperCaseNames = names.map(name -> name.toUpperCase());

        // Subscribe to the transformed Flux and print each uppercase name
        upperCaseNames.subscribe(
            name -> System.out.println("Uppercase Name: " + name),
            error -> System.err.println("Error: " + error),
            () -> System.out.println("Done processing names!")
        );
    }
}