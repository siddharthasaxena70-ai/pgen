package com.mgtech.SOs.ResponseSO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WebClientHelperSO {
	private String connectionId;
	private String region;
	private String connectionName;
	private String sourceJiraUrl;
	private String sourceJiraUserEmail;
	private String sourceJiraApiToken;
	private String destinationJiraUrl;
	private String destinationUserJiraEmail;
	private String destinationApiJiraToken;

}
