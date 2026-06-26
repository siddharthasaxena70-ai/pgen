package com.mgtech.config;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.ResponseSpec;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.mgtech.SOs.ResponseSO.WebClientHelperSO;
import com.mgtech.external.services.ConnectionExternalServices;
import com.mgtech.resourceHelper.CONSTANTS;
import com.mgtech.resourceHelper.MicroResponseConversionHelper;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class ConfigWebClientBuilder {

	private final ConnectionExternalServices connectionExternalServices;

	private final MicroResponseConversionHelper microResponseConversionHelper;

	public ConfigWebClientBuilder(ConnectionExternalServices connectionExternalServices,
			MicroResponseConversionHelper microResponseConversionHelper) {
		this.connectionExternalServices = connectionExternalServices;
		this.microResponseConversionHelper = microResponseConversionHelper;
	}

	public Mono<ResponseSpec> getWebClient(String apiUrl, String typeOfRequestor, String connectionId)
			throws JsonProcessingException {
		return this.getConnectionDetails(connectionId).map(webClientHelperSO -> {
			String baseUrl = null;
			String email = null;
			String apiToken = null;

			if (webClientHelperSO != null) {
				if (typeOfRequestor.equalsIgnoreCase(CONSTANTS.SOURCE)) {
					baseUrl = webClientHelperSO.getSourceJiraUrl();
					email = webClientHelperSO.getSourceJiraUserEmail();
					apiToken = webClientHelperSO.getSourceJiraApiToken();
				} else if (typeOfRequestor.equalsIgnoreCase(CONSTANTS.DESTINATION)) {
					baseUrl = webClientHelperSO.getDestinationJiraUrl();
					email = webClientHelperSO.getDestinationUserJiraEmail();
					apiToken = webClientHelperSO.getDestinationApiJiraToken();
				}
			}

			WebClient webClient = WebClient.builder().baseUrl(baseUrl)
					.defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + getBasicAuth(email, decodeToken(apiToken)))
					.build();
			log.info("base Url " + baseUrl + " - " + email + " - " + apiToken);
			baseUrl = null;
			email = null;
			apiToken = null;

			return webClient.get().uri(apiUrl).retrieve();
		});
	}

	private String getBasicAuth(String email, String apiToken) {
		String credentials = email + ":" + apiToken;
		return java.util.Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
	}

	public static String decodeToken(String encodedToken) {
		return new String(Base64.getDecoder().decode(encodedToken), StandardCharsets.UTF_8);
	}

	public Mono<WebClientHelperSO> getConnectionDetails(String connectionId) {
		if (connectionId == null || connectionId.trim().isEmpty()) {
			return Mono.error(new IllegalArgumentException("Connection ID cannot be null or empty"));
		}
		return connectionExternalServices.getConnectionDetails(connectionId).map(response -> {
			return microResponseConversionHelper.responseConversionHelper(response, WebClientHelperSO.class);
		}).onErrorMap(e -> {
			if (e instanceof JsonProcessingException || e instanceof JsonMappingException) {
				return new RuntimeException("Failed to parse JSON response", e);
			} else {
				return e;
			}
		});
	}

}
