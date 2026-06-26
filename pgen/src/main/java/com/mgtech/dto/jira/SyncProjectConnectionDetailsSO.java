package com.mgtech.dto.jira;

import lombok.Data;

@Data
public class SyncProjectConnectionDetailsSO {

	private Long projectId;

	private String sourceProjectName;

	private Long sourceProjectId;

	private String destinationProjectName;

	private Long destinationProjectId;

	private String connectionId;

}
