package com.mgtech.service;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mgtech.SOs.ResponseSO.JiraConnectionResponseDTO;
import com.mgtech.SOs.getissue.GetIssueSO;
import com.mgtech.SOs.getissue.ResponseSO.IssueTypeSO;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ConfigService {

	Flux<IssueTypeSO> getIssueTypesAll(String typeOfRequestor, String connectionId);

	public Mono<JiraConnectionResponseDTO> getConnectionById(String connectionId) throws JsonProcessingException;

	public Mono<List<GetIssueSO>> getAllIssuesData(String projectKey, List<String> issueTypes,String typeOfRequestor, String connectionId) throws JsonProcessingException;
	
	public Mono<JiraConnectionResponseDTO> getConnectionDetails(String connectionId) throws JsonProcessingException;
}
