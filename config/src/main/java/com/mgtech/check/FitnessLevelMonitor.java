package com.mgtech.check;

import java.util.concurrent.TimeUnit;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.functions.BiFunction;

public class FitnessLevelMonitor {
    // Representing heart rate observable
    public static Observable<Integer> heartRateObservable() {
        // Simulate heart rate data stream
    	System.out.println("heartRateObservable hitted");
        return Observable.interval(1, TimeUnit.SECONDS)
                .map(tick -> (int) (Math.random() * 100) + 50);
    }

    // Representing step count observable
    public static Observable<Integer> stepCountObservable() {
        // Simulate step count data stream
        return Observable.interval(1, TimeUnit.SECONDS)
                .map(tick -> (int) (Math.random() * 500) + 1000);
    }

    public static void main(String[] args) {
        Observable<String> fitnessLevelObservable = Observable.zip(
                heartRateObservable(),
                stepCountObservable(),
                FitnessLevelMonitor::calculateFitnessLevel
        );

        // Subscribe to the fitness level observable and print updates
        fitnessLevelObservable.subscribe(fitnessLevel -> {
            System.out.println("Current Fitness Level: " + fitnessLevel);
        });
    }

    // Method to calculate fitness level based on heart rate and step count
    private static String calculateFitnessLevel(int heartRate, int stepCount) {
        // Simple calculations for demonstration purposes
        int fitnessScore = (int) (0.2 * heartRate + 0.8 * stepCount);

        if (fitnessScore < 600) {
            return "Sedentary";
        } else if (fitnessScore < 800) {
            return "Moderately Active";
        } else if (fitnessScore < 1000) {
            return "Very Active";
        } else {
            return "Extremely Active";
        }
    }
}