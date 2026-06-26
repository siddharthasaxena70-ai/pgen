package com.mgtech.dto.jira;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetSyncProcessRequestSO {
	private String query;
	private String startAt;
	private String maxResults;
	private String typeOfRequestor;
	private String connectionId;
}
