package com.mgtech.SOs.ResponseSO;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JiraConnectionResponseDTO {

	private String connectionId;
	private String region;
	private String connectionName;
	private String sourceJiraUrl;
	private String sourceJiraUserEmail;
	private String destinationJiraUrl;
	private String destinationUserJiraEmail;
	private LocalDateTime createdDate;

	public String getFormattedCreatedDate() {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS");
		return createdDate.format(formatter);
	}
}
