package com.mgtech.service;

import org.springframework.web.reactive.function.client.WebClient;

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
import com.mgtech.entity.SyncProjectConnectionDetails;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface JiraConnectionService {

	public String encodeToken(String token);

	public String decodeToken(String encodedToken);

	public String createId();

	public String buildUri(String baseUrl, String path, String permissions);

	public Mono<Boolean> checkPermissions(WebClient webClient, String url, String userEmail, String token,
			String instance);

	public Mono<TestConnection> testConnectionForJira(TestConnection testConnection);

	public Mono<JiraConnectionResponseDTO> createJiraConnection(JiraConnectionRequestDTO jiraConnectionRequestDTO);

	public Flux<JiraConnectionResponseDTO> getAllConnections(int page, int size);

	public Mono<JiraConnectionResponseDTO> getConnectionById(String connectionId);

	public Mono<Void> deleteConnection(String connectionId);

	public Mono<JiraConnectionResponseDTO> updateJiraConnection(JiraConnectionRequestDTO jiraConnectionRequestDTO,
			String connectionId);

	public Flux<ProjectReponseSO> getProjects(String query, String startAt, String maxResults, String typeOfRequestor,
			String connectionId);

	public Flux<JiraProject> getProjectUsingId(String id, String typeOfRequestor, String connectionId);

	public Flux<WorkflowResponseSO> getWorkflowStatuses(String typeOfRequestor, String connectionId);

	public Flux<CustomFieldsResponseSO> getAllFields(String query, String startAt, String maxResults,
			String typeOfRequestor, String connectionId);

	public Flux<PrioritiesResponseSO> getPriorities(String priorityName, String typeOfRequestor, String connectionId);

	public Flux<UserResponseSO> getUsers(String typeOfRequestor, String connectionId);

	public Flux<UserResponseSO> getUser(String userName, String typeOfRequestor, String connectionId);

	public Flux<IssueTypeSO> getIssueTypesAll(String typeOfRequestor, String connectionId);

	public Mono<SyncProjectConnectionDetailsSO> createProjectWithConnectionId(
			SyncProjectConnectionDetails projectDetails);
}