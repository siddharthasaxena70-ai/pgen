package com.mgtech.handler;

//import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.log;

import java.util.Collections;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.mgtech.config.WebClientCallBuilder;
import com.mgtech.dto.ConnectionResponse;
import com.mgtech.dto.ErrorDTO;
import com.mgtech.dto.jira.CustomFieldsResponseSO;
import com.mgtech.dto.jira.IssueTypeSO;
import com.mgtech.dto.jira.JiraConnectionRequestDTO;
import com.mgtech.dto.jira.JiraProject;
import com.mgtech.dto.jira.PrioritiesResponseSO;
import com.mgtech.dto.jira.ProjectReponseSO;
import com.mgtech.dto.jira.TestConnection;
import com.mgtech.dto.jira.UserResponseSO;
import com.mgtech.dto.jira.WorkflowResponseSO;
import com.mgtech.entity.SyncProjectConnectionDetails;
import com.mgtech.exception.InvalidTokenException;
import com.mgtech.exception.JiraConnectionExceptionHandler;
import com.mgtech.exception.JiraConnectionGlobalBusinessException;
import com.mgtech.service.JiraConnectionService;

import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class JiraConnectionHandler {

	public final JiraConnectionService jiraConnectionService;
	public final Validator validator;
	public final JiraConnectionExceptionHandler exceptionHandler;
	public final WebClientCallBuilder webClientCallBuilder;

	public JiraConnectionHandler(JiraConnectionService jiraConnectionService, Validator validator,
			JiraConnectionExceptionHandler exceptionHandler, WebClientCallBuilder webClientCallBuilder) {
		this.jiraConnectionService = jiraConnectionService;
		this.validator = validator;
		this.exceptionHandler = exceptionHandler;
		this.webClientCallBuilder = webClientCallBuilder;
	}

	public Mono<ServerResponse> createJiraConnection(ServerRequest request) {
		return request.bodyToMono(JiraConnectionRequestDTO.class).flatMap(dto -> {
			BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(dto, "JiraConnectionRequestDTO");
			validator.validate(dto, bindingResult);
			if (bindingResult.hasErrors()) {
				String errorMessage = bindingResult.getFieldError().getDefaultMessage();
//                        return exceptionHandler.handleValidationErrors(bindingResult);
				return ServerResponse.badRequest()
						.bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(errorMessage))));
			} else {
				return jiraConnectionService.createJiraConnection(dto)
						.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
						.onErrorResume(InvalidTokenException.class, e -> {
							log.error("Invalid token: {}", e.getMessage());
							return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
									new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
						}).onErrorResume(e -> {
							log.error("Failed to create Jira connection: {}", e.getMessage());
							return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
									new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
						});
			}
		});
	}

	public Mono<ServerResponse> testConnectionForJira(ServerRequest request) {
		return request.bodyToMono(TestConnection.class).flatMap(dto -> {
			BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(dto, "TestConnection");
			validator.validate(dto, bindingResult);
			if (bindingResult.hasErrors()) {
				return exceptionHandler.handleValidationErrors(bindingResult);
			} else {
				return jiraConnectionService.testConnectionForJira(dto)
						.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
						.onErrorResume(e -> {
							log.error("Failed to test Jira connection: {}", e.getMessage());
							return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
									new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
						});
			}
		});
	}

	public Mono<ServerResponse> getAllConnections(ServerRequest request) {
		int page = Integer.parseInt(request.queryParam("page").orElse("0"));
		int size = Integer.parseInt(request.queryParam("size").orElse("10"));
		return jiraConnectionService.getAllConnections(page, size).collectList()
				.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
				.onErrorResume(e -> {
					log.error("Failed to get all connections: {}", e.getMessage());
					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> deleteConnection(ServerRequest request) {
		String connectionId = request.pathVariable("connectionId");

		if (connectionId == null || connectionId.isEmpty() || "null".equals(connectionId)) {
			return ServerResponse.badRequest().bodyValue(
					new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Invalid connection ID"))));
		}

		return jiraConnectionService.deleteConnection(connectionId).then(ServerResponse.noContent().build())
				.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {
					log.error("Failed to delete connection: {}", e.getMessage());
					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(IllegalArgumentException.class, e -> {
					log.error("Invalid connection ID: {}", e.getMessage());
					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> getConnectionById(ServerRequest request) {
		String connectionId = request.pathVariable("connectionId");
		return jiraConnectionService.getConnectionById(connectionId)
				.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
				.onErrorResume(e -> {
					log.error("Failed to get connection by ID: {}", e.getMessage());
					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> updateJiraConnection(ServerRequest request) {
		String connectionId = request.pathVariable("connectionId");
		log.info("Received update Jira connection request for ID: {}", connectionId);
		return request.bodyToMono(JiraConnectionRequestDTO.class)
				.flatMap(jiraConnectionRequestDTO -> jiraConnectionService
						.updateJiraConnection(jiraConnectionRequestDTO, connectionId)
						.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
						.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

							return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
									new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
						}).onErrorResume(e -> {

							return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
									new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
						}));
	}

	public Mono<ServerResponse> getProjects(ServerRequest request) {
		String query = request.queryParam("query").orElse("");
		String startAt = request.queryParam("startAt").orElse("0");
		String maxResults = request.queryParam("maxResults").orElse("50");
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return ServerResponse.ok()
				.body(jiraConnectionService.getProjects(query, startAt, maxResults, typeOfRequestor, connectionId),
						ProjectReponseSO.class)
				.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(e -> {

					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> getProjectUsingId(ServerRequest request) {
		String id = request.pathVariable("id");
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return ServerResponse.ok().body(jiraConnectionService.getProjectUsingId(id, typeOfRequestor, connectionId),
				JiraProject.class);
	}

	public Mono<ServerResponse> getWorkflowStatuses(ServerRequest request) {
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return ServerResponse.ok().body(jiraConnectionService.getWorkflowStatuses(typeOfRequestor, connectionId),
				WorkflowResponseSO.class).onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(e -> {

					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> getAllFields(ServerRequest request) {
		String query = request.queryParam("query").orElse("");
		String startAt = request.queryParam("startAt").orElse("0");
		String maxResults = request.queryParam("maxResults").orElse("50");
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return ServerResponse.ok()
				.body(jiraConnectionService.getAllFields(query, startAt, maxResults, typeOfRequestor, connectionId),
						CustomFieldsResponseSO.class)
				.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(e -> {

					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> getPriorities(ServerRequest request) {
		String priorityName = request.queryParam("priorityName").orElse("");
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return ServerResponse.ok()
				.body(jiraConnectionService.getPriorities(priorityName, typeOfRequestor, connectionId),
						PrioritiesResponseSO.class)
				.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(e -> {

					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> getUsers(ServerRequest request) {
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return ServerResponse.ok()
				.body(jiraConnectionService.getUsers(typeOfRequestor, connectionId), UserResponseSO.class)
				.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(e -> {

					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> searchUser(ServerRequest request) {
		String userName = request.queryParam("userName").orElse("");
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return ServerResponse.ok()
				.body(jiraConnectionService.getUser(userName, typeOfRequestor, connectionId), UserResponseSO.class)
				.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(e -> {

					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> getIssueTypesAll(ServerRequest request) {
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		return ServerResponse.ok()
				.body(jiraConnectionService.getIssueTypesAll(typeOfRequestor, connectionId), IssueTypeSO.class)
				.onErrorResume(JiraConnectionGlobalBusinessException.class, e -> {

					return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				}).onErrorResume(e -> {

					return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
							new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
				});
	}

	public Mono<ServerResponse> syncProjectDetails(ServerRequest request) {
		return request.bodyToMono(SyncProjectConnectionDetails.class).flatMap(dto -> {
			BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(dto,
					"SyncProjectConnectionDetails");
			validator.validate(dto, bindingResult);
			if (bindingResult.hasErrors()) {
				return exceptionHandler.handleValidationErrors(bindingResult);
			} else {
				return jiraConnectionService.createProjectWithConnectionId(dto)
						.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
						.onErrorResume(e -> {
							return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
									new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
						});
			}
		});
	}

	public Mono<ServerResponse> getWebClientBuild(ServerRequest request) {
		String apiUrl = request.queryParam("apiUrl").orElse("");
		String connectionId = request.queryParam("connectionId").orElse("");
		String typeOfRequestor = request.queryParam("typeOfRequestor").orElse("");

		if (StringUtils.isNotEmpty(apiUrl) && StringUtils.isNotBlank(apiUrl) && StringUtils.isNotEmpty(typeOfRequestor)
				&& StringUtils.isNotBlank(typeOfRequestor) && StringUtils.isNotEmpty(connectionId)
				&& StringUtils.isNotBlank(connectionId)) {
			return ServerResponse.ok().bodyValue(
					new ConnectionResponse<>(webClientCallBuilder.getWebClient(apiUrl, typeOfRequestor, connectionId)));
		} else {
			return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(new ConnectionResponse<>(
					Collections.singletonList(new ErrorDTO("Reuquest info was not proper, please check."))));
		}

	}

	public Mono<ServerResponse> getConnectionDetails(ServerRequest request) {
		String connectionId = request.queryParam("connectionId").orElse("");
		if (StringUtils.isNotEmpty(connectionId) && StringUtils.isNotBlank(connectionId)) {
			log.info("conn******** " + connectionId);
			return webClientCallBuilder.getConnectionDetails(connectionId)
					.flatMap(response -> ServerResponse.ok().bodyValue(new ConnectionResponse<>(response)))
					.onErrorResume(e -> {
						log.error("Failed to get connection by ID: {}", e.getMessage());
						return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(
								new ConnectionResponse<>(Collections.singletonList(new ErrorDTO(e.getMessage()))));
					});
		} else {
			return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(new ConnectionResponse<>(
					Collections.singletonList(new ErrorDTO("Reuquest info was not proper, please check."))));
		}

	}

}