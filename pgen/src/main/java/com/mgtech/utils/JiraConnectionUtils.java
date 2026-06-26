package com.mgtech.utils;

import java.time.LocalDateTime;

import org.springframework.beans.BeanUtils;

import com.mgtech.dto.jira.JiraConnectionRequestDTO;
import com.mgtech.dto.jira.JiraConnectionResponseDTO;
import com.mgtech.dto.jira.SyncProjectConnectionDetailsSO;
import com.mgtech.dto.jira.WebClientHelperSO;
import com.mgtech.entity.JiraConnection;
import com.mgtech.entity.SyncProjectConnectionDetails;

public class JiraConnectionUtils {

	public static JiraConnection dtoToEntity(JiraConnectionRequestDTO jiraConnectionRequestDTO, String connectionId,
			LocalDateTime createdDate) {
		JiraConnection jiraConnection = new JiraConnection(connectionId, jiraConnectionRequestDTO.getConnectionName(),
				jiraConnectionRequestDTO.getSourceJiraUrl(), jiraConnectionRequestDTO.getSourceJiraUserEmail(),
				jiraConnectionRequestDTO.getSourceJiraApiToken(), jiraConnectionRequestDTO.getDestinationJiraUrl(),
				jiraConnectionRequestDTO.getDestinationUserJiraEmail(),
				jiraConnectionRequestDTO.getDestinationApiJiraToken(), jiraConnectionRequestDTO.getRegion());
		jiraConnection.setCreatedDate(createdDate);
		return jiraConnection;
	}

	public static JiraConnectionResponseDTO entityToDto(JiraConnection jiraConnection) {
		JiraConnectionResponseDTO jiraConnectionResponseDTO = new JiraConnectionResponseDTO();
		BeanUtils.copyProperties(jiraConnection, jiraConnectionResponseDTO);
		return jiraConnectionResponseDTO;
	}

	public static WebClientHelperSO WebClientHelperSOBuilder(JiraConnection jiraConnection) {
		WebClientHelperSO webClientHelperSO = new WebClientHelperSO();
		BeanUtils.copyProperties(jiraConnection, webClientHelperSO);
		return webClientHelperSO;
	}

	public static SyncProjectConnectionDetailsSO syncProjectEntityToSO(
			SyncProjectConnectionDetails syncProjectConnectionDetails) {
		SyncProjectConnectionDetailsSO syncProjectConnectionDetailsSO = new SyncProjectConnectionDetailsSO();
		BeanUtils.copyProperties(syncProjectConnectionDetails, syncProjectConnectionDetailsSO);
		return syncProjectConnectionDetailsSO;
	}

}
