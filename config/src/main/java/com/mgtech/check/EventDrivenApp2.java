package com.mgtech.check;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class EventDrivenApp2 {

    public static void main(String[] args) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Enter your input (type 'exit' to quit):");

        // Observable that emits user inputs
        Observable<String> userInputObservable = Observable.create(emitter -> {
            String input;
            while ((input = reader.readLine()) != null) {
                if ("exit".equalsIgnoreCase(input)) {
                    emitter.onComplete(); // Completing the stream
                    break;
                }
                emitter.onNext(input); // Emit the user input
            }
        });

        // Subscriber that processes the emitted inputs
        Disposable disposable = userInputObservable
                .subscribeOn(Schedulers.io()) // Process inputs on IO thread
                .observeOn(Schedulers.computation()) // Observe on computation thread for CPU-bound tasks
                .subscribe(
                        input -> {
                            // Simulate processing
                            System.out.println("Processing: " + input);
                            // Simulate delay using scheduler
                            Schedulers.computation().scheduleDirect(() -> {
                                try {
                                    Thread.sleep(1000); // Simulate delay
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            });
                        },
                        throwable -> {
                            System.err.println("Error: " + throwable.getMessage());
                        },
                        () -> {
                            System.out.println("Input stream completed.");
                            try {
                                reader.close();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                );

        // Dispose of the subscription when not needed
        // For example, when the application is closing
         disposable.dispose();
    }
} 