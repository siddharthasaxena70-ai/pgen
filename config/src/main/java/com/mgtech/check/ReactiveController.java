package com.mgtech.check;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping(value = "reactive")
public class ReactiveController {

	// Simulates a non-blocking, streaming response with error handling
	@GetMapping("/numbers2")
	public Flux<Integer> getNumbers2() {
		return Flux.range(1, 10).delayElements(Duration.ofSeconds(1)) // Simulates delay
				.doOnError(Throwable::printStackTrace) // Handle errors
				.subscribeOn(Schedulers.boundedElastic()) // Use a thread pool for processing
				.log(); // Logs each emitted item for demo purposes
	}

	@GetMapping("/numbers1")
	public Flux<Integer> getNumbers1() {
		return Flux.range(1, 10).delayElements(Duration.ofSeconds(1)).log().onErrorResume(Throwable.class,
				e -> Flux.just(-1)); // Handling all exceptions
	}
	
	
	
	
	
	// Turn 2
	
	@GetMapping("/processData")
	public Flux<String> processData() {
		return Flux.range(1, 10)
				.map(this::simulateProcessing)
				.subscribeOn(Schedulers.boundedElastic()) // Process on elastic thread pool
				.log();
	}

	private String simulateProcessing(int data) {
		try {
			// Simulate processing time
			TimeUnit.SECONDS.sleep(1);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		return "Processed data: " + data;
	}
	
	@GetMapping("/greetings-blocking")
    public String getGreetingBlocking() throws InterruptedException {
        // Simulate a blocking operation by delaying for 1 second
        TimeUnit.SECONDS.sleep(1);
        System.out.println("greetings-blocking called");
        return "Hello, World! (Blocking)";
    }

}