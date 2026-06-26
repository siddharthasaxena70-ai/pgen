package com.mgtech.handler;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mgtech.SOs.ConnectionResponse;
import com.mgtech.SOs.ErrorDTO;
import com.mgtech.SOs.getissue.ResponseSO.IssueTypeSO;
import com.mgtech.config.ConfigWebClientBuilder;
import com.mgtech.exception.JiraConnectionGlobalBusinessException;
import com.mgtech.service.ConfigService;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class ConfigHandler {

	@Autowired
	ConfigService configService;

	@Autowired
	ConfigWebClientBuilder configWebClientBuilder;

	public Mono<ServerResponse> getAllIssuesData(ServerRequest request) throws JsonProcessingException {
		String projectKey = request.queryParam("projectKey").orElse("");
		List<String> issueTypes = request.queryParams().get("issueTypes");
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return configService.getAllIssuesData(projectKey, issueTypes,typeOfRequestor, connectionId)
				.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
				.onErrorResume(e -> {
					log.error("Failed to get connection by ID: {}", e.getMessage());
					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> getIssueTypesAll(ServerRequest request) {
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		log.info("main call**************** " + typeOfRequestor + " - connectionId- " + connectionId);
		return ServerResponse.ok()
				.body(configService.getIssueTypesAll(typeOfRequestor, connectionId), IssueTypeSO.class)
				.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(e -> {

					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> getConnectionById(ServerRequest request) throws JsonProcessingException {
		String connectionId = request.pathVariable("connectionId");
		return configWebClientBuilder.getConnectionDetails(connectionId)
				.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
				.onErrorResume(e -> {
					log.error("Failed to get connection by ID: {}", e.getMessage());
					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

}