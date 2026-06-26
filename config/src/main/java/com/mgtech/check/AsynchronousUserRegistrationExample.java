package com.mgtech.check;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.stream.IntStream;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

class User {
	private String name;
	private String email;

	public User(String name, String email) {
		this.name = name;
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}
}

class RegistrationResult {
	private boolean successful;
	private String message;

	public RegistrationResult(boolean successful, String message) {
		this.successful = successful;
		this.message = message;
	}

	public boolean isSuccessful() {
		return successful;
	}

	public String getMessage() {
		return message;
	}
}

class UserRegistrationService {
	private ExecutorService executor = Executors.newCachedThreadPool();

	public CompletableFuture<RegistrationResult> registerUserAsync(User user) {
		return CompletableFuture.supplyAsync(() -> {
			try {
				// Simulate asynchronous validation and registration logic
				try {
					TimeUnit.SECONDS.sleep(1);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				if (user.getName().isEmpty() || user.getEmail().isEmpty()) {
					throw new RuntimeException("Validation failed: Name and email are required.");
				}

				// Registration successful
				return new RegistrationResult(true, "User registered successfully!");
			} catch (RuntimeException e) {
				// Registration failed due to validation error
				return new RegistrationResult(false, e.getMessage());
			}
		}, executor);
	}

	public void shutdown() {
		executor.shutdown();
	}
}

public class AsynchronousUserRegistrationExample {
	public static void main(String[] args){
		UserRegistrationService registrationService = new UserRegistrationService();

		User user1 = new User("Alice", "alice@example.com");
		User user2 = new User("", "bob@example.com"); // Invalid user for demonstration

		registerUser(registrationService, user1)
				.thenAccept(result -> System.out.println("User1 Registration: " + result));

		registerUser(registrationService, user2)
				.thenAccept(result -> System.out.println("User2 Registration: " + result));

		// Graceful shutdown of the executor
		registrationService.shutdown();
	}

	private static CompletableFuture<String> registerUser(UserRegistrationService registrationService, User user) {
		return registrationService.registerUserAsync(user)
				.thenApply(result -> {
					if (result.isSuccessful()) {
						return "Registration successful for " + user.getName();
					} else {
						return "Registration failed: " + result.getMessage();
					}
				});
	}
}