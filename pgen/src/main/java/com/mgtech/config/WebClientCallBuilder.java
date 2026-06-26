package com.mgtech.config;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.ResponseSpec;

import com.mgtech.dto.jira.WebClientHelperSO;
import com.mgtech.repo.JiraConnectionRepo;
import com.mgtech.resourceHelper.CONSTANTS;
import com.mgtech.utils.JiraConnectionUtils;

import io.micrometer.common.util.StringUtils;
import reactor.core.publisher.Mono;

@Component
public class WebClientCallBuilder {

	private final JiraConnectionRepo jiraConnectionRepo;

	public WebClientCallBuilder(JiraConnectionRepo jiraConnectionRepo) {
		this.jiraConnectionRepo = jiraConnectionRepo;
	}

	public Mono<ResponseSpec> getWebClient(String apiUrl, String typeOfRequestor, String connectionId) {
		return getConnectionDetails(connectionId).map(webClientHelperSO -> {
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

	public Mono<WebClientHelperSO> getConnectionDetails(String connectionId) {
		if (StringUtils.isEmpty(connectionId) && StringUtils.isBlank(connectionId)) {
			return Mono.error(new IllegalArgumentException("Connection ID cannot be null or empty"));
		}
		return jiraConnectionRepo.findById(connectionId)// .cast(JiraConnection.class)
				.map(JiraConnectionUtils::WebClientHelperSOBuilder)
				.switchIfEmpty(Mono.error(
						new IllegalArgumentException("The connection with ID " + connectionId + " does not exist")))
				.onErrorResume(IllegalArgumentException.class, e -> {
					return Mono.error(new IllegalArgumentException("Invalid connection ID " + connectionId));
				});
	}

	public static String decodeToken(String encodedToken) {
		return new String(Base64.getDecoder().decode(encodedToken), StandardCharsets.UTF_8);
	}

}
