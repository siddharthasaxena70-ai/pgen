package com.mgtech.check;
import reactor.core.publisher.Flux;
import java.util.stream.Collectors;

public class ReactiveMapExample {

    public static void main(String[] args) {
        // Create a Flux of strings
        Flux<String> strings = Flux.just("hello", "world", "reactive", "programming");

        // Step 1: Map each string to its uppercase version
        Flux<String> upperCasedStrings = strings.map(String::toUpperCase);

        // Step 2: Map each uppercase string to its length
        Flux<Integer> stringLengths = upperCasedStrings.map(String::length);

        // Collect the results into a list for printing
        stringLengths
                .collectList()
                .subscribe(lengths -> System.out.println("String lengths: " + lengths));
    }
}