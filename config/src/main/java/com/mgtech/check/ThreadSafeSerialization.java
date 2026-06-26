package com.mgtech.check;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.concurrent.atomic.AtomicReference;

public class ThreadSafeSerialization {

    private final Sinks.One<String> sink = Sinks.one();
    private final AtomicReference<String> sharedData = new AtomicReference<>("");

    public void updateData(String newData) {
        // Update the shared data atomically
        sharedData.set(newData);
        // Serialize the data to the sink
        sink.tryEmitValue(serializeData(sharedData.get()));
    }

    private String serializeData(String data) {
        // Perform serialization (just a mock serialization here)
        return "Serialized: " + data;
    }

    public Flux<String> getSerializedData() {
        return sink.asFlux();
    }

    public static void main(String[] args) {
        ThreadSafeSerialization threadSafeSerialization = new ThreadSafeSerialization();

        // Simulate multiple threads updating the data
        Thread thread1 = new Thread(() -> threadSafeSerialization.updateData("Data from Thread 1"));
        Thread thread2 = new Thread(() -> threadSafeSerialization.updateData("Data from Thread 2"));

        thread1.start();
        thread2.start();

        // Subscribe to serialized data
        threadSafeSerialization.getSerializedData().subscribe(data -> {
            System.out.println("Received: " + data);
        });
    }
}