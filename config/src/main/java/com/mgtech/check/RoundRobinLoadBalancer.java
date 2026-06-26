package com.mgtech.check;

import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinLoadBalancer {
	private final List<String> servers;
	private final AtomicInteger nextServerIndex = new AtomicInteger();

	public RoundRobinLoadBalancer(List<String> servers) {
		this.servers = servers;
	}

	public Flux<String> balanceLoad(Flux<String> requests) {
		return requests.flatMap(request -> {
			String server = getNextServer();
			return Flux.just(server).log();
		});
	}

	private String getNextServer() {
		int currentIndex = nextServerIndex.getAndUpdate((index) -> (index + 1) % servers.size());
		return servers.get(currentIndex);
	}

	public static void main(String[] args) {
		List<String> servers = List.of("server1", "server2", "server3");
		RoundRobinLoadBalancer loadBalancer = new RoundRobinLoadBalancer(servers);

		Flux<String> requests = Flux.just("req1", "req2", "req3", "req4", "req5")
				.repeat(); // Simulate continuous requests

		loadBalancer.balanceLoad(requests)
				.subscribeOn(Schedulers.boundedElastic()) // Process requests on separate threads
				.blockLast(); // Wait for the last request to complete
	}
}