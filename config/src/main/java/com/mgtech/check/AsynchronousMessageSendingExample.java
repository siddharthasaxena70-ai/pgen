package com.mgtech.check;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

class MessageSender {

	public CompletableFuture<String> sendMessageAsync(String message) {
		return CompletableFuture.supplyAsync(() -> {
			// Simulate a asynchronous task taking time
			try {
				TimeUnit.SECONDS.sleep(2);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			// Check for server availability
			boolean isServerAvailable = simulateServerCheck();
			if(isServerAvailable) {
				return "Message sent: " + message;
			}else {
				throw new RuntimeException("Server is unavailable.");
			}
		});
	}

	private boolean simulateServerCheck() {
		// Simulate server availability check
		return Math.random() < 0.5; // 50% chance of server being available
	}
}

public class AsynchronousMessageSendingExample {

	public static void main(String[] args){
		MessageSender sender = new MessageSender();
		String message = "Hello, this is a test message!";

		CompletableFuture<String> future = sender.sendMessageAsync(message);

		future.whenComplete((result, throwable) -> {
			if (throwable != null) {
				// Handle failure
				System.err.println("Message sending failed: " + throwable.getMessage());
				// Provide feedback to the user here
				System.out.println("Sorry, message could not be sent. Server is unavailable.");
			} else {
				// Handle success
				System.out.println(result);
				// Provide feedback to the user here
				System.out.println("Message sent successfully!");
			}
		});

		// Main thread continues doing other work here...
		System.out.println("Main thread doing other work...");
	}
}