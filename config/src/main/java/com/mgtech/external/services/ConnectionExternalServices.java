package com.mgtech.external.services;

import org.springframework.http.ResponseEntity;

/*
 * @FeignClient(name = CONSTANTS.CONNECTIONS) public interface
 * ConnectionExternalServices {
 * 
 * @GetMapping(CONSTANTS.GET_CLIENT_BUILDER) Mono<ResponseSpec>
 * getWebClient(@RequestParam("apiUrl") String url,
 * 
 * @RequestParam("typeOfRequestor") String
 * typeOfRequestor, @RequestParam("connectionId") String connectionId);
 * 
 * }
 */

/*
 * @FeignClient(name = CONSTANTS.CONNECTIONS, url = "http://localhost:8080") //
 * , configuration = FeignConfig.class) public interface
 * ConnectionExternalServices {
 * 
 * @GetMapping(CONSTANTS.GET_CLIENT_BUILDER) Mono<ResponseSpec>
 * getWebClient(@RequestParam("apiUrl") String url,
 * 
 * @RequestParam("typeOfRequestor") String
 * typeOfRequestor, @RequestParam("connectionId") String connectionId); }
 */

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.ResponseSpec;

import com.mgtech.resourceHelper.CONSTANTS;

import reactor.core.publisher.Mono;

@Service
public class ConnectionExternalServices {

	private final WebClient webClient;

	public ConnectionExternalServices(WebClient.Builder webClientBuilder) {
		this.webClient = webClientBuilder.baseUrl("http://localhost:8080").build();
	}

	public Mono<ResponseSpec> getWebClient(String apiUrl, String typeOfRequestor, String connectionId) {
		return Mono.defer(() -> Mono.just(webClient.get()
				.uri(uriBuilder -> uriBuilder.path(CONSTANTS.GET_CLIENT_BUILDER).queryParam("apiUrl", apiUrl)
						.queryParam("typeOfRequestor", typeOfRequestor).queryParam("connectionId", connectionId)
						.build())
				.retrieve()));
	}

	public Mono<String> getConnection(String connectionId) {
	    return webClient.get()
	           .uri("/api/connection/{connectionId}", connectionId)
	           .retrieve()
	           .bodyToMono(String.class);
	}
	
	public Mono<String> getConnectionDetails(String connectionId) {
	    return webClient.get()
	           .uri("/api/getConnectionDetails?connectionId="+connectionId)
	           .retrieve()
	           .bodyToMono(String.class);
	}

}
