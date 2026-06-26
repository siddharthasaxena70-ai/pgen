package com.mgtech.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.mgtech.config.JiraProperties;
import com.mgtech.config.WebClientCallBuilder;
import com.mgtech.dto.jira.CustomFieldsResponseSO;
import com.mgtech.dto.jira.IssueTypeSO;
import com.mgtech.dto.jira.JiraConnectionRequestDTO;
import com.mgtech.dto.jira.JiraConnectionResponseDTO;
import com.mgtech.dto.jira.JiraProject;
import com.mgtech.dto.jira.PrioritiesResponseSO;
import com.mgtech.dto.jira.ProjectReponseSO;
import com.mgtech.dto.jira.SyncProjectConnectionDetailsSO;
import com.mgtech.dto.jira.TestConnection;
import com.mgtech.dto.jira.UserResponseSO;
import com.mgtech.dto.jira.WorkflowResponseSO;
import com.mgtech.entity.JiraConnection;
import com.mgtech.entity.SyncProjectConnectionDetails;
import com.mgtech.exception.InvalidTokenException;
import com.mgtech.exception.JiraConnectionGlobalBusinessException;
import com.mgtech.repo.JiraConnectionRepo;
import com.mgtech.repo.SyncProjectDetailsRepo;
import com.mgtech.resourceHelper.CONSTANTS;
import com.mgtech.service.JiraConnectionService;
import com.mgtech.utils.JiraConnectionUtils;

import io.netty.handler.timeout.TimeoutException;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@Slf4j
public class JiraConnectionsServiceImpl implements JiraConnectionService {

	private final JiraConnectionRepo jiraConnectionRepo;
	private final DatabaseClient databaseClient;
	private final JiraProperties jiraProperties;

	private final WebClientCallBuilder webClientBuilder;
	private final SyncProjectDetailsRepo syncProjectDetailsRepo;

	public JiraConnectionsServiceImpl(JiraConnectionRepo jiraConnectionRepo, DatabaseClient databaseClient,
			JiraProperties jiraProperties, WebClientCallBuilder webClientBuilder,
			SyncProjectDetailsRepo syncProjectDetailsRepo) {
		this.jiraConnectionRepo = jiraConnectionRepo;
		this.databaseClient = databaseClient;
		this.jiraProperties = jiraProperties;
		this.webClientBuilder = webClientBuilder;
		this.syncProjectDetailsRepo = syncProjectDetailsRepo;
		log.info("Permissions endpoint: {}", jiraProperties.getPermissionsEndpoint());
	}

	public String encodeToken(String token) {
		return Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
	}

	public String decodeToken(String encodedToken) {
		return new String(Base64.getDecoder().decode(encodedToken), StandardCharsets.UTF_8);
	}

	public String createId() {
		return UUID.randomUUID().toString();
	}

	public String buildUri(String baseUrl, String path, String permissions) {
		UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl).path(path);
		if (permissions != null && !permissions.isEmpty()) {
			builder.queryParam("permissions", permissions);
		}
		String uri = builder.build().toUriString();
		log.debug("Built URI: {}", uri);
		return uri;
	}

	public Mono<Boolean> checkPermissions(WebClient webClient, String url, String userEmail, String token,
			String instance) {
		String auth = userEmail + ":" + token;
		log.info("Checking permissions for user {} on {} Jira", userEmail, instance);
		String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));

		return webClient.get().uri(url).header("Authorization", "Basic " + encodedAuth).retrieve()
				.bodyToMono(String.class).doOnNext(response -> log.info("Response from Jira server: {}", response))
				.map(body -> {
					JSONObject jsonObject = new JSONObject(body);
					boolean hasAdminPermission = jsonObject.getJSONObject("permissions").getJSONObject("ADMINISTER")
							.getBoolean("havePermission");
					if (!hasAdminPermission) {
						throw new InvalidTokenException(
								"User does not have administrator permissions on " + instance + " Jira");
					}
					return hasAdminPermission;
				});
	}

	public Mono<TestConnection> testConnectionForJira(TestConnection testConnection) {
		String sourcePermissionUrl = buildUri(testConnection.getJiraUrl(), jiraProperties.getPermissionsEndpoint(),
				"ADMINISTER");
		WebClient webClient = WebClient.create();
		return checkPermissions(webClient, sourcePermissionUrl, testConnection.getJiraUserEmail(),
				testConnection.getJiraApiToken(), "source").flatMap(hasSourceAdminPermission -> {
					if (!hasSourceAdminPermission) {
						log.error("User does not have admin permission for instance the email is {} ",
								testConnection.getJiraUserEmail());
						throw new JiraConnectionGlobalBusinessException(
								"User does not have admin permission for source instance");
					}
					log.info("User has admin permission for source instance");
					return Mono.just(testConnection);
				});
	}

	public Mono<JiraConnectionResponseDTO> createJiraConnection(JiraConnectionRequestDTO jiraConnectionRequestDTO) {
		WebClient webClient = WebClient.create();
		String sourceJiraPermissionUrl = buildUri(jiraConnectionRequestDTO.getSourceJiraUrl(),
				jiraProperties.getPermissionsEndpoint(), "ADMINISTER");
		String destinationPermissionsUrl = buildUri(jiraConnectionRequestDTO.getDestinationJiraUrl(),
				jiraProperties.getPermissionsEndpoint(), "ADMINISTER");

		log.info("Initiating admin permission check for source Jira URL: {}", sourceJiraPermissionUrl);
		log.info("Initiating admin permission check for destination Jira URL: {}", destinationPermissionsUrl);

		Mono<Boolean> sourcePermissionCheck = checkPermissions(webClient, sourceJiraPermissionUrl,
				jiraConnectionRequestDTO.getSourceJiraUserEmail(), jiraConnectionRequestDTO.getSourceJiraApiToken(),
				"source");
		Mono<Boolean> destinationPermissionCheck = checkPermissions(webClient, destinationPermissionsUrl,
				jiraConnectionRequestDTO.getDestinationUserJiraEmail(),
				jiraConnectionRequestDTO.getDestinationApiJiraToken(), "destination");

		return Mono.zip(sourcePermissionCheck, destinationPermissionCheck).flatMap(results -> {
			boolean hasSourceAdminPermission = results.getT1();
			boolean hasDestinationAdminPermission = results.getT2();

			if (!hasSourceAdminPermission) {
				log.error("Source user lacks admin permissions, access denied for source Jira URL: {} and email: {}",
						jiraConnectionRequestDTO.getSourceJiraUrl(), jiraConnectionRequestDTO.getSourceJiraUserEmail());
				throw new JiraConnectionGlobalBusinessException(
						"User does not have administrator permissions on source Jira");
			}

			if (!hasDestinationAdminPermission) {
				log.error(
						"Destination user lacks admin permissions, access denied for destination Jira URL: {} and email: {}",
						jiraConnectionRequestDTO.getDestinationJiraUrl(),
						jiraConnectionRequestDTO.getDestinationUserJiraEmail());
				throw new JiraConnectionGlobalBusinessException(
						"User does not have administrator permissions on destination Jira");
			}

			log.info("Both source and destination users confirmed as admins, proceeding with connection creation");
			return createConnectionProcess(jiraConnectionRequestDTO, webClient);
		});
	}

	private Mono<JiraConnectionResponseDTO> createConnectionProcess(JiraConnectionRequestDTO jiraConnectionRequestDTO,
			WebClient webClient) {
		log.info("Starting the connection creation process for source user: {}",
				jiraConnectionRequestDTO.getSourceJiraUserEmail());

		String encodedSourceToken = encodeToken(jiraConnectionRequestDTO.getSourceJiraApiToken());
		String encodedDestinationToken = encodeToken(jiraConnectionRequestDTO.getDestinationApiJiraToken());

		jiraConnectionRequestDTO.setSourceJiraApiToken(encodedSourceToken);
		jiraConnectionRequestDTO.setDestinationApiJiraToken(encodedDestinationToken);

		JiraConnection jiraConnection = JiraConnectionUtils.dtoToEntity(jiraConnectionRequestDTO, createId(),
				LocalDateTime.now());

		return insertJiraConnection(jiraConnection).map(JiraConnectionUtils::entityToDto).onErrorResume(e -> {
			log.error("Failed to create JIRA connection: {}", e.getMessage());
			return Mono.error(new JiraConnectionGlobalBusinessException("Failed to create JIRA connection"));
		});
	}

	private Mono<JiraConnection> insertJiraConnection(JiraConnection jiraConnection) {
		log.info("Inserting JIRA connection details into the database for user {}",
				jiraConnection.getSourceJiraUserEmail());
		String sql = "INSERT INTO jira_connection (connection_id, connection_name, source_jira_url, source_jira_user_email, source_jira_api_token, destination_jira_url, destination_user_jira_email, destination_api_jira_token, created_date, region) VALUES (:connectionId, :connectionName, :sourceJiraUrl, :sourceJiraUserEmail, :sourceJiraApiToken, :destinationJiraUrl, :destinationUserJiraEmail, :destinationApiJiraToken, :createdDate, :region)";

		return databaseClient.sql(sql).bind("connectionId", jiraConnection.getConnectionId())
				.bind("connectionName", jiraConnection.getConnectionName())
				.bind("sourceJiraUrl", jiraConnection.getSourceJiraUrl())
				.bind("sourceJiraUserEmail", jiraConnection.getSourceJiraUserEmail())
				.bind("sourceJiraApiToken", jiraConnection.getSourceJiraApiToken())
				.bind("destinationJiraUrl", jiraConnection.getDestinationJiraUrl())
				.bind("destinationUserJiraEmail", jiraConnection.getDestinationUserJiraEmail())
				.bind("destinationApiJiraToken", jiraConnection.getDestinationApiJiraToken())
				.bind("createdDate", jiraConnection.getCreatedDate()).bind("region", jiraConnection.getRegion()).fetch()
				.rowsUpdated().then(Mono.just(jiraConnection)).doOnSuccess(savedEntity -> log
						.info("Inserted JIRA connection details for user {}", savedEntity.getSourceJiraUserEmail()))
				.onErrorResume(e -> {
					log.error("Failed to insert JIRA connection details: {}", e.getMessage());
					return Mono.error(
							new JiraConnectionGlobalBusinessException("Failed to insert JIRA connection details"));
				});
	}

	public Flux<JiraConnectionResponseDTO> getAllConnections(int page, int size) {

		if (page < 0 || size <= 0) {
			log.error("Invalid pagination parameters. Page: {}, Size: {}", page, size);
			throw new IllegalArgumentException("Page index must be non-negative, and size must be positive.");
		}
		Pageable pageable = PageRequest.of(page, size);
		return jiraConnectionRepo.findAll(pageable).map(JiraConnectionUtils::entityToDto)
				.timeout(Duration.ofSeconds(10)).onErrorMap(TimeoutException.class, e -> {
					log.error("Timeout occurred while fetching JIRA connections: {}", e.getMessage());
					return new JiraConnectionGlobalBusinessException(
							"Timeout occurred while fetching JIRA connections");
				}).onErrorMap(DataAccessException.class, e -> {
					log.error("Failed to fetch JIRA connections: {}", e.getMessage());
					return new JiraConnectionGlobalBusinessException("Failed to fetch JIRA connections");
				}).onErrorResume(IllegalArgumentException.class, e -> {
					log.error("Invalid page or size parameter: {}", e.getMessage());
					return Flux.error(new JiraConnectionGlobalBusinessException("Invalid page or size parameter"));
				});
	}

	public Mono<JiraConnectionResponseDTO> getConnectionById(String connectionId) {
		if (connectionId == null || connectionId.trim().isEmpty()) {
			log.error("Connection ID cannot be null or empty");
			return Mono.error(new IllegalArgumentException("Connection ID cannot be null or empty"));
		}
		return jiraConnectionRepo.findById(connectionId).map(JiraConnectionUtils::entityToDto)
				.switchIfEmpty(Mono.error(new JiraConnectionGlobalBusinessException(
						"The connection with ID " + connectionId + " does not exist")))
				.doOnError(e -> log.error("Failed to fetch connection with ID: {}", connectionId));
	}

	public Mono<Void> deleteConnection(String connectionId) {
		if (connectionId == null || "null".equals(connectionId) || connectionId.trim().isEmpty()) {
			log.error("Connection ID cannot be null or empty");
			return Mono.error(new IllegalArgumentException("Connection ID cannot be null or empty"));
		}

		return jiraConnectionRepo.findById(connectionId)
				.switchIfEmpty(Mono.error(
						new IllegalArgumentException("The connection with ID " + connectionId + " does not exist")))
				.flatMap(existingConnection -> jiraConnectionRepo.deleteById(connectionId))
				.doOnSuccess(unused -> log.info("Successfully deleted connection with ID: {}", connectionId))
				.onErrorResume(IllegalArgumentException.class, e -> {
					log.error("Invalid connection ID: {}", e.getMessage());
					return Mono.error(new IllegalArgumentException("Invalid connection ID " + connectionId));
				}).onErrorResume(DataAccessException.class, e -> {
					log.error("Failed to delete connection: {}", e.getMessage());
					return Mono.error(new JiraConnectionGlobalBusinessException("Failed to delete connection"));
				});
	}

	public Mono<JiraConnectionResponseDTO> updateJiraConnection(JiraConnectionRequestDTO jiraConnectionRequestDTO,
			String connectionId) {
		return jiraConnectionRepo.findById(connectionId)
				.switchIfEmpty(Mono.error(new JiraConnectionGlobalBusinessException(
						"The connection with ID " + connectionId + " does not exist")))
				.flatMap(existingConnection -> {
					// Use existing tokens if not provided in the request
					String sourceJiraApiToken = jiraConnectionRequestDTO.getSourceJiraApiToken() != null
							&& !jiraConnectionRequestDTO.getSourceJiraApiToken().isEmpty()
									? jiraConnectionRequestDTO.getSourceJiraApiToken()
									: decodeToken(existingConnection.getSourceJiraApiToken());
					String destinationApiJiraToken = jiraConnectionRequestDTO.getDestinationApiJiraToken() != null
							&& !jiraConnectionRequestDTO.getDestinationApiJiraToken().isEmpty()
									? jiraConnectionRequestDTO.getDestinationApiJiraToken()
									: decodeToken(existingConnection.getDestinationApiJiraToken());

					String sourceJiraPermissionUrl = buildUri(jiraConnectionRequestDTO.getSourceJiraUrl(),
							jiraProperties.getPermissionsEndpoint(), "ADMINISTER");
					String destinationPermissionsUrl = buildUri(jiraConnectionRequestDTO.getDestinationJiraUrl(),
							jiraProperties.getPermissionsEndpoint(), "ADMINISTER");

					WebClient webClient = WebClient.create();
					Mono<Boolean> sourcePermissionCheck = checkPermissions(webClient, sourceJiraPermissionUrl,
							jiraConnectionRequestDTO.getSourceJiraUserEmail(), sourceJiraApiToken, "source");
					Mono<Boolean> destinationPermissionCheck = checkPermissions(webClient, destinationPermissionsUrl,
							jiraConnectionRequestDTO.getDestinationUserJiraEmail(), destinationApiJiraToken,
							"destination");

					return Mono.zip(sourcePermissionCheck, destinationPermissionCheck).flatMap(results -> {
						boolean hasSourceAdminPermission = results.getT1();
						boolean hasDestinationAdminPermission = results.getT2();

						if (!hasSourceAdminPermission) {
							log.error(
									"Source user lacks admin permissions, access denied for source Jira URL: {} and email: {}",
									jiraConnectionRequestDTO.getSourceJiraUrl(),
									jiraConnectionRequestDTO.getSourceJiraUserEmail());
							throw new InvalidTokenException("Invalid token for source Jira");
						}

						if (!hasDestinationAdminPermission) {
							log.error(
									"Destination user lacks admin permissions, access denied for destination Jira URL: {} and email: {}",
									jiraConnectionRequestDTO.getDestinationJiraUrl(),
									jiraConnectionRequestDTO.getDestinationUserJiraEmail());
							throw new InvalidTokenException("Invalid token for destination Jira");
						}

						log.info(
								"Both source and destination users confirmed as admins, proceeding with connection update");

						// Encode the tokens before storing them
						String encodedSourceToken = encodeToken(sourceJiraApiToken);
						String encodedDestinationToken = encodeToken(destinationApiJiraToken);

						existingConnection.setConnectionName(jiraConnectionRequestDTO.getConnectionName());
						existingConnection.setSourceJiraUserEmail(jiraConnectionRequestDTO.getSourceJiraUserEmail());
						existingConnection.setSourceJiraApiToken(encodedSourceToken);
						existingConnection
								.setDestinationUserJiraEmail(jiraConnectionRequestDTO.getDestinationUserJiraEmail());
						existingConnection.setDestinationApiJiraToken(encodedDestinationToken);

						return jiraConnectionRepo.save(existingConnection);
					}).cast(JiraConnection.class).map(JiraConnectionUtils::entityToDto).onErrorResume(e -> {
						log.error("Failed to update JIRA connection: {}", e.getMessage());
						return Mono.error(new JiraConnectionGlobalBusinessException(
								"Failed to update JIRA connection due to: " + e.getMessage()));
					});
				});
	}

	public Flux<ProjectReponseSO> getProjects(String query, String startAt, String maxResults, String typeOfRequestor,
			String connectionId) {
		// Validate parameters
		if (connectionId == null || connectionId.isEmpty()) {
			return Flux.error(new JiraConnectionGlobalBusinessException("connection id was null"));
		}

		// Build API URL
		String apiUrl = CONSTANTS.API_3 + CONSTANTS.PROJECT + CONSTANTS.SEARCH + "?query=" + query + "&startAt="
				+ startAt + "&maxResults=" + maxResults;
		return webClientBuilder.getWebClient(apiUrl, typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(ProjectReponseSO.class)).retry(3).parallel()
				.runOn(Schedulers.parallel()).sequential().onErrorResume(error -> {
					return Mono.error(new JiraConnectionGlobalBusinessException("Failed to fetch the projects"));
				});
	}

	public Flux<JiraProject> getProjectUsingId(String id, String typeOfRequestor, String connectionId) {
		String apiUrl = CONSTANTS.API_2 + CONSTANTS.PROJECT + id;
		return webClientBuilder.getWebClient(apiUrl, typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(JiraProject.class)).onErrorResume(error -> {
					return Mono.error(new JiraConnectionGlobalBusinessException("Failed to get Project Details"));
				});
	}

	public Flux<WorkflowResponseSO> getWorkflowStatuses(String typeOfRequestor, String connectionId) {

		String apiUrl = CONSTANTS.API_3 + CONSTANTS.STATUS;
		return webClientBuilder.getWebClient(apiUrl, typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(WorkflowResponseSO.class))
				.distinctUntilChanged(WorkflowResponseSO::getName).groupBy(WorkflowResponseSO::getName)
				.flatMap(group -> group.next()).onErrorResume(error -> {
					return Mono.error(new JiraConnectionGlobalBusinessException("Failed to fetch the workflows"));
				});
	}

	public Flux<CustomFieldsResponseSO> getAllFields(String query, String startAt, String maxResults,
			String typeOfRequestor, String connectionId) {

		return webClientBuilder
				.getWebClient(CONSTANTS.API_3 + CONSTANTS.FIELD + CONSTANTS.SEARCH + "?query=" + query + "&startAt="
						+ startAt + "&maxResults=" + maxResults, typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(CustomFieldsResponseSO.class))
				// .filter(field -> field.isCustom())
				.distinct().onErrorResume(error -> {
					return Mono.error(new JiraConnectionGlobalBusinessException("Failed to fetch the fields"));
				});
	}

	public Flux<PrioritiesResponseSO> getPriorities(String priorityName, String typeOfRequestor, String connectionId) { // don't
																														// have
																														// query
		// param to pass

		return webClientBuilder
				.getWebClient(CONSTANTS.API_3 + CONSTANTS.PRIORITY + CONSTANTS.SEARCH + "?priorityName=" + priorityName,
						typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(PrioritiesResponseSO.class)).onErrorResume(error -> {
					return Mono.error(new JiraConnectionGlobalBusinessException("Failed to fetch the priorities"));
				});
	}

	public Flux<UserResponseSO> getUsers(String typeOfRequestor, String connectionId) { // don't have query param to
																						// pass
		return webClientBuilder
				.getWebClient(CONSTANTS.API_3 + CONSTANTS.USERS + CONSTANTS.SEARCH, typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(UserResponseSO.class)).onErrorResume(error -> {
					return Mono.error(new JiraConnectionGlobalBusinessException("Failed to fetch the users."));
				});
	}

	public Flux<UserResponseSO> getUser(String userName, String typeOfRequestor, String connectionId) {
		return webClientBuilder
				.getWebClient(CONSTANTS.API_3 + CONSTANTS.USER + CONSTANTS.SEARCH + "?query=" + userName,
						typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(UserResponseSO.class)).onErrorResume(error -> {
					return Mono.error(
							new JiraConnectionGlobalBusinessException("Failed to fetch the users from UI param"));
				});
	}

	public Flux<IssueTypeSO> getIssueTypesAll(String typeOfRequestor, String connectionId) {
		String apiUrl = CONSTANTS.API_3 + CONSTANTS.ISSUE_TYPE;
		return webClientBuilder.getWebClient(apiUrl, typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(IssueTypeSO.class)).parallel() // Convert
				// to
				// parallel
				// Flux
				.runOn(Schedulers.parallel()) // Run each parallel stream on a different thread
				.sequential() // Convert back to sequential Flux after parallel processing
				.onErrorResume(error -> {
					return Mono.error(new JiraConnectionGlobalBusinessException("Failed to fetch Issue Types"));
				});
	}

	// save calls for Projects and other
	/*
	 * @Transactional public Mono<SyncProjectConnectionDetailsSO>
	 * createProjectWithConnectionId( SyncProjectConnectionDetails projectDetails) {
	 * if
	 * (!syncProjectDetailsRepo.findByConnectionId(projectDetails.getConnectionId())
	 * ) { return
	 * syncProjectDetailsRepo.save(projectDetails).map(JiraConnectionUtils::
	 * syncProjectEntityToSO) .onErrorResume(e -> { return Mono.error(new
	 * RuntimeException("Transaction failed, rolled back", e)); }); } else { return
	 * Mono.error(new
	 * RuntimeException("Projects are already exists for this connectionId")); } }
	 */

	// @Transactional
	public Mono<SyncProjectConnectionDetailsSO> createProjectWithConnectionId(
			SyncProjectConnectionDetails projectDetails) {
		return syncProjectDetailsRepo.existsByConnectionId(projectDetails.getConnectionId()).flatMap(exists -> {
			if (!exists) {
				return syncProjectDetailsRepo.save(projectDetails).map(JiraConnectionUtils::syncProjectEntityToSO)
						.onErrorResume(e -> {
							return Mono.error(new RuntimeException("Transaction failed, rolled back", e));
						});
			} else {
				if (true) {
					return updateProjectWithConnectionId(projectDetails);
				} else {
					return Mono.error(
							new RuntimeException("Sync Project deatils are already exists for this connectionId"));
				}
			}
		});
	}

	public Mono<SyncProjectConnectionDetailsSO> updateProjectWithConnectionId(
			SyncProjectConnectionDetails projectDetails) {
		return syncProjectDetailsRepo.findByConnectionId(projectDetails.getConnectionId()).flatMap(existingProject -> {
			if (existingProject != null) {
				existingProject.setSourceProjectName(projectDetails.getSourceProjectName());
				existingProject.setSourceProjectId(projectDetails.getSourceProjectId());
				existingProject.setDestinationProjectName(projectDetails.getDestinationProjectName());
				existingProject.setDestinationProjectId(projectDetails.getDestinationProjectId());
				return syncProjectDetailsRepo.save(existingProject).map(JiraConnectionUtils::syncProjectEntityToSO)
						.onErrorResume(e -> {
							return Mono.error(new RuntimeException("Transaction failed, rolled back", e));
						});
			} else {
				return Mono.error(new RuntimeException("Project not found for this connectionId"));
			}
		});
	}

}