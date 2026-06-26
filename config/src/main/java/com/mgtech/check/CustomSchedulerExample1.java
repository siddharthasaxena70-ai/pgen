package com.mgtech.check;

import reactor.core.publisher.Flux;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class CustomSchedulerExample1 {

    public static void main(String[] args) {
        // Create a custom thread pool with a fixed number of threads
        int numThreads = 4;
        ThreadFactory threadFactory = r -> new Thread(r, "custom-scheduler-thread-" + r.hashCode());
        ExecutorService customExecutor = Executors.newFixedThreadPool(numThreads, threadFactory);

        // Create a custom scheduler from the executor
        Scheduler customScheduler = Schedulers.fromExecutor(customExecutor);

        // Create a reactive stream
        Flux<Integer> flux = Flux.range(1, 10)
                .doOnNext(i -> System.out.println("Publishing on main thread: " + Thread.currentThread().getName()))
                .publishOn(customScheduler) // Subscribe on custom scheduler
                .map(i -> i * i)
                .doOnNext(i -> System.out.println("Processing on custom thread: " + Thread.currentThread().getName()))
                .subscribeOn(customScheduler) // Subscribe on custom scheduler
                .doOnNext(i -> System.out.println("Subscribing on custom thread: " + Thread.currentThread().getName()));

        // Subscribe to the reactive stream and process the events
        flux.subscribe();
    }
}