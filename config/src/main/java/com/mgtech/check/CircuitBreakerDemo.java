package com.mgtech.check;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.atomic.AtomicInteger;

class CircuitBreaker {
    private enum State { CLOSED, OPEN, HALF_OPEN }

    private State state = State.CLOSED;
    private final int failureThreshold = 3;
    private final int successThreshold = 2;
    private final long timeoutMillis = 5000; // 5 seconds
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicInteger successCount = new AtomicInteger(0);
    private long lastFailureTime = 0;

    public Mono<String> callService() {
        switch (state) {
            case OPEN:
                if (System.currentTimeMillis() - lastFailureTime > timeoutMillis) {
                    state = State.HALF_OPEN; 
                } else {
                    return Mono.just("Service is currently unavailable!");
                }
                break;
            case HALF_OPEN:
                // Allow a single request to test service
                break;
            case CLOSED:
                break;
        }

        return simulateServiceCall()
            .doOnSuccess(response -> reset())
            .doOnError(error -> recordFailure())
            .onErrorReturn("Default response on failure");
    }

    private Mono<String> simulateServiceCall() {
        // Simulate service call (20% chance of failure)
        return Mono.defer(() -> {
            boolean success = Math.random() < 0.8;
            return success ? Mono.just("Service call succeeded!")
                           : Mono.error(new RuntimeException("Service call failed!"));
        });
    }

    private void recordFailure() {
        if (failureCount.incrementAndGet() >= failureThreshold) {
            state = State.OPEN;
            lastFailureTime = System.currentTimeMillis();
        }
    }

    private void reset() {
        successCount.incrementAndGet();
        if (successCount.get() >= successThreshold) {
            state = State.CLOSED;
            successCount.set(0); // reset success counter
            failureCount.set(0); // reset failure counter after success
        }
    }
}

public class CircuitBreakerDemo {
    public static void main(String[] args) {
        CircuitBreaker circuitBreaker = new CircuitBreaker();

        // Simulate service calls in a reactive manner.
        for (int i = 0; i < 10; i++) {
            circuitBreaker.callService()
                .subscribeOn(Schedulers.boundedElastic())
                .doOnNext(response -> System.out.println("Response: " + response))
                .doOnError(error -> System.out.println("Error: " + error.getMessage()))
                .subscribe();
        }

        try {
            Thread.sleep(20000); // Wait for all async calls to finish
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}