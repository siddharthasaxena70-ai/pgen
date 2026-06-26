package com.mgtech.check;

import reactor.core.publisher.Flux;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CustomSchedulerExample {

	public static void main(String[] args) {
		// Create a custom scheduler with a fixed thread pool size of 4
		Scheduler customScheduler = createCustomScheduler(4);

		Flux.range(1, 10)
				// Publish elements on the custom scheduler
				.publishOn(customScheduler)
				.map(data -> intensiveCalculation(data))
				.log()
				// Subscribe and process elements on the main thread
				.subscribe();

		// Shutdown the custom scheduler after all elements are processed
		customScheduler.dispose();
	}

	private static Scheduler createCustomScheduler(int threadPoolSize) {
		ScheduledExecutorService executor = Executors.newScheduledThreadPool(threadPoolSize);
		return Schedulers.fromExecutor(executor);
	}

	private static int intensiveCalculation(int data) {
		// Simulate an intensive calculation taking some time
		try {
			Thread.sleep(100);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		return data * data;
	}
 }