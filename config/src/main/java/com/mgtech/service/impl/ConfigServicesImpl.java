package com.mgtech.service.impl;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mgtech.SOs.ResponseSO.JiraConnectionResponseDTO;
import com.mgtech.SOs.getissue.GetIssueSO;
import com.mgtech.SOs.getissue.ResponseSO.IssueTypeSO;
import com.mgtech.config.ConfigWebClientBuilder;
import com.mgtech.exception.JiraConnectionGlobalBusinessException;
import com.mgtech.external.services.ConnectionExternalServices;
import com.mgtech.resourceHelper.CONSTANTS;
import com.mgtech.resourceHelper.MicroResponseConversionHelper;
import com.mgtech.service.ConfigService;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@Slf4j
public class ConfigServicesImpl implements ConfigService {

	@Autowired
	ConnectionExternalServices connectionExternalServices;

	@Autowired
	MicroResponseConversionHelper microResponseConversionHelper;

	@Autowired
	ConfigWebClientBuilder configWebClientBuilder;

	public Flux<IssueTypeSO> getIssueTypesAll(String typeOfRequestor, String connectionId) {
		log.info("call came here****************");
		String apiUrl = CONSTANTS.API_3 + CONSTANTS.ISSUE_TYPE;
		return connectionExternalServices.getWebClient(apiUrl, typeOfRequestor, connectionId)
				.flatMapMany(response -> response.bodyToFlux(IssueTypeSO.class)).parallel().runOn(Schedulers.parallel())
				.sequential().doOnNext(response -> log.info("response ******************* " + response))
				.onErrorResume(error -> {
					return Mono.error(new JiraConnectionGlobalBusinessException(
							"Failed to fetch Issue Types:** " + error.getMessage()));
				});
	}

	public Mono<JiraConnectionResponseDTO> getConnectionById(String connectionId) {
		if (connectionId == null || connectionId.trim().isEmpty()) {
			log.error("Connection ID cannot be null or empty");
			return Mono.error(new IllegalArgumentException("Connection ID cannot be null or empty"));
		}
		return connectionExternalServices.getConnection(connectionId).map(response -> {
			log.info("response " + response);
			return microResponseConversionHelper.responseConversionHelper(response, JiraConnectionResponseDTO.class);
		}).onErrorMap(e -> {
			if (e instanceof JsonProcessingException || e instanceof JsonMappingException) {
				log.error("Failed to parse JSON response", e);
				return new RuntimeException("Failed to parse JSON response", e);
			} else {
				return e;
			}
		}).doOnError(e -> log.error("Failed to fetch connection with ID: {}", connectionId));
	}

	public Mono<JiraConnectionResponseDTO> getConnectionDetails(String connectionId) {
		if (connectionId == null || connectionId.trim().isEmpty()) {
			log.error("Connection ID cannot be null or empty");
			return Mono.error(new IllegalArgumentException("Connection ID cannot be null or empty"));
		}
		return connectionExternalServices.getConnection(connectionId).map(response -> {
			log.info("response " + response);
			return microResponseConversionHelper.responseConversionHelper(response, JiraConnectionResponseDTO.class);
		}).onErrorMap(e -> {
			if (e instanceof JsonProcessingException || e instanceof JsonMappingException) {
				log.error("Failed to parse JSON response", e);
				return new RuntimeException("Failed to parse JSON response", e);
			} else {
				return e;
			}
		}).doOnError(e -> log.error("Failed to fetch connection with ID: {}", connectionId));
	}

	public Mono<List<GetIssueSO>> getAllIssuesData(String projectKey, List<String> issueTypes, String typeOfRequestor,
			String connectionId) throws JsonProcessingException {
		Flux<List<String>> issueKeys = getIssueKeys(projectKey, issueTypes, typeOfRequestor, connectionId);
		return issueKeys.flatMap(Flux::fromIterable).flatMap(t -> {
			log.info("ttttt************* "+t.toString());
			try {
				return getIssueData(t, typeOfRequestor, connectionId);
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return null;
		}).collectList();
	}

	private Flux<List<String>> getIssueKeys(String projectKey, List<String> issueTypes, String typeOfRequestor,
			String connectionId) throws JsonProcessingException {
		String apiUrl = CONSTANTS.API_3 + CONSTANTS.SEARCH + "?jql=project=" + projectKey + " AND type in ("
				+ String.join(",", issueTypes) + ")" + "&expand=comments,attachments";

		return configWebClientBuilder.getWebClient(apiUrl, typeOfRequestor, connectionId).flatMapMany(result -> {
			log.info("response issue key*************** "+result);
			ObjectMapper objectMapper = new ObjectMapper();
			return result.bodyToMono(String.class)
					.flatMap(body -> {
						try {
							JsonNode rootNode = objectMapper.readTree(body);
							Flux<String> issueTypeFlux = Flux.fromIterable(rootNode.get("issues")).flatMap(issueNode -> {
								String issueTypeName = issueNode.get("key").asText();
								log.info("******issueTypeName " + issueTypeName);
								return Mono.just(issueTypeName);
							});
							return issueTypeFlux.collectList();
						} catch (IOException e) {
							return Mono.error(new RuntimeException("Error parsing JSON", e));
						}
					})
					.onErrorResume(error -> {
						return Mono.error(
								new JiraConnectionGlobalBusinessException("Failed to fetch Issue Types:** " + error.getMessage()));
					});
		});
	}

	private Mono<GetIssueSO> getIssueData(String issueKey, String typeOfRequestor, String connectionId)
			throws JsonProcessingException {
		String apiUrl = "/rest/api/3/issue/" + issueKey;
		return configWebClientBuilder.getWebClient(apiUrl, typeOfRequestor, connectionId)
				.flatMap(response -> response.bodyToMono(GetIssueSO.class))
				.onErrorResume(
						error -> Mono.error(new JiraConnectionGlobalBusinessException("Failed to get Project Details")))
				.flatMap(issueData -> {
					// createIssues(issueData).subscribe(response -> {
					// logger.info("IssueResponseSO: " + response);
					// }, error -> {
					// System.err.println("Error creating issue: " + error.getMessage());
					// });
					return Mono.just(issueData);
				});
	}

	/*
	 * public Mono<List<GetIssueSO>> getAllIssuesData(String projectKey,
	 * List<String> issueTypes) { Mono<List<String>> issueKeys =
	 * getIssueKeys(projectKey, issueTypes); return
	 * issueKeys.flatMapMany(Flux::fromIterable).flatMap(this::getIssueData).
	 * collectList(); }
	 * 
	 * private Mono<List<String>> getIssueKeys(String projectKey, List<String>
	 * issueTypes) { String apiUrl = CONSTANTS.API_3 + CONSTANTS.SEARCH +
	 * "?jql=project=" + projectKey + " AND type in (" + String.join(",",
	 * issueTypes) + ")" + "&expand=comments,attachments"; return
	 * webClientBuilder.getWebClient(apiUrl).bodyToMono(String.class).flatMap(result
	 * -> { ObjectMapper objectMapper = new ObjectMapper(); JsonNode rootNode; try {
	 * rootNode = objectMapper.readTree(result); } catch (IOException e) { return
	 * Mono.error(new RuntimeException("Error parsing JSON", e)); } Flux<String>
	 * issueTypeFlux = Flux.fromIterable(rootNode.get("issues")).flatMap(issueNode
	 * -> { String issueTypeName = issueNode.get("key").asText();
	 * logger.info("******issueTypeName " + issueTypeName); return
	 * Mono.just(issueTypeName); }); return issueTypeFlux.collectList();
	 * }).onErrorResume(error -> errorHandling.errorMessageResolver(error,
	 * String.class)); }
	 * 
	 * private Mono<GetIssueSO> getIssueData(String issueKey) { String apiUrl =
	 * "/rest/api/3/issue/" + issueKey; return
	 * webClientBuilder.getWebClient(apiUrl).bodyToMono(GetIssueSO.class).flatMap(
	 * issueData -> {
	 * 
	 * // //createIssues(issueData).subscribe(response -> {
	 * //logger.info("IssueResponseSO: " + response); }, error -> { //
	 * System.err.println("Error creating issue: " + error.getMessage()); }); //
	 * return Mono.just(issueData); }).onErrorResume(error ->
	 * errorHandling.errorMessageResolver(error, GetIssueSO.class)); }
	 * 
	 * // creating calls
	 * 
	 * public Mono<IssueResponseSO> createIssues(GetIssueSO issueData) {
	 * logger.info("IssueCreationSO " + issueData); IssueCreationSO creationData =
	 * new IssueCreationSO(); CreateIssueProjectSO projectSO = new
	 * CreateIssueProjectSO(); IssueCreationFieldsSO issueCreationFieldsSO = new
	 * IssueCreationFieldsSO(); CreateIssueTypeSO issueTypeSO = new
	 * CreateIssueTypeSO(); CreateIssueDescription descriptionSO = new
	 * CreateIssueDescription(); CreateIssueContent createIssueContentSO = new
	 * CreateIssueContent(); CreateIssueContentItem contentItemSO = new
	 * CreateIssueContentItem();
	 * 
	 * List<CreateIssueContentItem> contentItemListSO = new
	 * ArrayList<CreateIssueContentItem>(); List<CreateIssueContent>
	 * createIssueContentListSO = new ArrayList<CreateIssueContent>();
	 * 
	 * projectSO.setKey(issueData.getFields().getProject().getKey());
	 * issueTypeSO.setName(issueData.getFields().getIssuetype().getName());
	 * 
	 * descriptionSO.setType(issueData.getFields().getDescription().getType());
	 * descriptionSO.setVersion(issueData.getFields().getDescription().getVersion())
	 * ;
	 * 
	 * for (GetIssueContent content :
	 * issueData.getFields().getDescription().getContent()) {
	 * createIssueContentSO.setType(content.getType()); for (ContentItem content2 :
	 * content.getContent()) { contentItemSO.setType(content2.getType());
	 * contentItemSO.setText(content2.getText());
	 * contentItemListSO.add(contentItemSO); }
	 * createIssueContentSO.setContent(contentItemListSO); }
	 * createIssueContentListSO.add(createIssueContentSO);
	 * descriptionSO.setContent(createIssueContentListSO);
	 * 
	 * issueCreationFieldsSO.setIssuetype(issueTypeSO);
	 * issueCreationFieldsSO.setProject(projectSO);
	 * issueCreationFieldsSO.setDescription(descriptionSO);
	 * issueCreationFieldsSO.setSummary(issueData.getFields().getSummary());
	 * 
	 * creationData.setFields(issueCreationFieldsSO);
	 * 
	 * logger.info("****** creationData " + creationData.toString());
	 * 
	 * Mono<IssueResponseSO> s =
	 * webClientBuilder.postClientCall("/rest/api/3/issue")
	 * .body(BodyInserters.fromValue(creationData)).retrieve().bodyToMono(
	 * IssueResponseSO.class) .flatMap(result -> { logger.info("add comment " +
	 * addCommentInIssue( issueData.getFields().getComment().getComments().get(0),
	 * result.getKey())); return Mono.just(result); }).onErrorResume(error -> {
	 * return errorHandling.errorMessageResolver(error, IssueResponseSO.class); });
	 * logger.info("********* create issue error " + s.toString()); return s; }
	 * 
	 * public Mono<String> addCommentInIssue(GetIssueCommentItems
	 * getIssueCommentItems, String key) { logger.info("IssueCreationSO " + key);
	 * return webClientBuilder.postClientCall("/rest/api/3/issue/" + key +
	 * "/comment")
	 * .body(BodyInserters.fromValue(getIssueCommentItems)).retrieve().bodyToMono(
	 * String.class).retry(3) .onErrorResume(error -> { return
	 * errorHandling.errorMessageResolver(error, String.class); }); }
	 * 
	 * public Mono<IssueResponseSO> createIssue(IssueCreationSO creationSO) {
	 * logger.info("IssueCreationSO " + creationSO); return
	 * webClientBuilder.postClientCall("/rest/api/3/issue").body(BodyInserters.
	 * fromValue(creationSO)).retrieve()
	 * .bodyToMono(IssueResponseSO.class).onErrorResume(error -> { return
	 * errorHandling.errorMessageResolver(error, IssueResponseSO.class); }); }
	 * 
	 * public Mono<List<GetIssueSO>> mapFromToIssueTypes(String projectKey,
	 * List<String> issueTypes, IssueMappingRequestSO data) { Mono<List<String>>
	 * issueKeys = getIssueKeys(projectKey, issueTypes); return
	 * issueKeys.flatMapMany(Flux::fromIterable).flatMap(issueKey ->
	 * getIssueDataMap(issueKey, data)) .collectList(); }
	 * 
	 * private Mono<GetIssueSO> getIssueDataMap(String issueKey,
	 * IssueMappingRequestSO data) { String apiUrl = "/rest/api/3/issue/" +
	 * issueKey; return
	 * webClientBuilder.getWebClient(apiUrl).bodyToMono(GetIssueSO.class).flatMap(
	 * issueData -> { createIssuesMap(issueData, data);
	 * 
	 * //createIssues(issueData, mapFrom, mapTo).subscribe(response -> {
	 * //logger.info("IssueResponseSO: " + response); }, error -> {
	 * //System.err.println("Error creating issue: " + error.getMessage()); });
	 * 
	 * return Mono.just(issueData); }).onErrorResume(error ->
	 * errorHandling.errorMessageResolver(error, GetIssueSO.class)); }
	 * 
	 * // creating calls
	 * 
	 * public Mono<IssueResponseSO> createIssuesMap(GetIssueSO issueData,
	 * IssueMappingRequestSO data) { IssueCreationSO creationData =
	 * mapFields(issueData, data); logger.info("creationData************ " +
	 * creationData); Mono<IssueResponseSO> s =
	 * webClientBuilder.postClientCall("/rest/api/3/issue")
	 * .body(BodyInserters.fromValue(setValueToField(issueData, "", "",
	 * creationData))).retrieve() .bodyToMono(IssueResponseSO.class) // //
	 * .flatMap(result -> { logger.info("add comment " + addCommentInIssue(
	 * //issueData.getFields().getComment().getComments().get(0), result.getKey()));
	 * // return Mono.just(result); }) .onErrorResume(error -> {
	 * logger.error("Error Occured " + error.getMessage()); return
	 * errorHandling.errorMessageResolver(error, IssueResponseSO.class); });
	 * logger.error("********* create issue error " + s.toString()); return s; }
	 */

}
