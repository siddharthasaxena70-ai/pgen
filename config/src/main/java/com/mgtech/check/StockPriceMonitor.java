package com.mgtech.check;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.util.concurrent.TimeUnit;

class FitnessTracker {
	public static void main(String[] args){
		// Simulate heart rate sensor data
		Observable<Integer> heartRateObservable = Observable.interval(1, TimeUnit.SECONDS)
				.map(tick -> (int) (Math.random() * 100 + 60))
				.subscribeOn(Schedulers.io());

		// Simulate step count sensor data
		Observable<Integer> stepCountObservable = Observable.interval(2, TimeUnit.SECONDS)
				.map(tick -> (int) (Math.random() * 1000 + 1000))
				.subscribeOn(Schedulers.io());

		// Calculate fitness level based on heart rate and step count
		Observable<String> fitnessLevelObservable = Observable.combineLatest(heartRateObservable, stepCountObservable,
				FitnessTracker::calculateFitnessLevel);

		// Subscribe to receive real-time fitness level updates
		fitnessLevelObservable.subscribe(fitnessLevel ->
				System.out.println("Real-time Fitness Level: " + fitnessLevel));

		try {
			Thread.sleep(60000); // Run for a minute
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	private static String calculateFitnessLevel(int heartRate, int stepCount) {
		String fitnessLevel;

		if (heartRate >= 60 && heartRate <= 70 && stepCount >= 1000) {
			fitnessLevel = "Good";
		} else if (heartRate >= 71 && heartRate <= 80 && stepCount >= 1500) {
			fitnessLevel = "Very Good";
		} else if (heartRate >= 81 && heartRate <= 90 && stepCount >= 2000) {
			fitnessLevel = "Excellent";
		} else {
			fitnessLevel = "Needs Improvement";
		}

		return fitnessLevel;
	}
}