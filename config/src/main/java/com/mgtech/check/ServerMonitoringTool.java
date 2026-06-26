package com.mgtech.check;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

class Alert {
	private final String message;
	private final int priority;

	public Alert(String message, int priority) {
		this.message = message;
		this.priority = priority;
	}

	public String getMessage() {
		return message;
	}

	public int getPriority() {
		return priority;
	}

	@Override
	public String toString() {
		return "Alert{" +
				"message='" + message + '\'' +
				", priority=" + priority +
				'}';
	}
}

public class ServerMonitoringTool {
	public static void main(String[] args){
		final int HIGH_PRIORITY_THRESHOLD = 8;

		Observable<Alert> alertObservable = Observable.create(emitter -> {
			// Simulate incoming alert messages asynchronously
			new Thread(() -> {
				while (!emitter.isDisposed()) {
					emitter.onNext(new Alert("Alert: Server CPU usage high!", 9));
					emitter.onNext(new Alert("Alert: Disk space low on /data", 7));
					emitter.onNext(new Alert("Alert: Application crashed!", 10));
					emitter.onNext(new Alert("Alert: Memory leak detected", 6));
					// Add more alerts as needed

					try {
						Thread.sleep(2000);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			}).start();
		});

		Scheduler processingScheduler = Schedulers.computation();
		Scheduler loggingScheduler = Schedulers.single();

		Disposable disposable = alertObservable
				.subscribeOn(Schedulers.io()) // Handle incoming alerts asynchronously on IO thread
				.observeOn(processingScheduler) // Process alerts asynchronously on computation thread
				.filter(alert -> alert.getPriority() >= HIGH_PRIORITY_THRESHOLD) // Filter high-priority alerts
				.subscribe(
						alert -> {
							// Process the high-priority alert
							processAlert(alert);
						},
						throwable -> System.err.println("Error processing alert: " + throwable.getMessage()),
						() -> System.out.println("Alert stream completed.")
				);

		// Keep the application running until we dispose the observable
		try {
			Thread.sleep(TimeUnit.MINUTES.toMillis(1));
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		disposable.dispose();
	}

	private static void processAlert(Alert alert) {
		// Simulate alert processing
		System.out.println("Processing high-priority alert: " + alert);
		try {
			Thread.sleep(500);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		// Log the alert
		logAlert(alert);
	}

	private static void logAlert(Alert alert) {
		System.out.println("Logging alert: " + alert);
	}
 }