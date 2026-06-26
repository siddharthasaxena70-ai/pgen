package com.mgtech.dto.jira;

import java.util.List;

import lombok.Data;

@Data
public class PrioritiesResponseSO {

	String id;
	String self;
	Boolean isLast;
	Integer maxResults;
	Integer startAt;
	Integer total;
	List<PrioritySO> values;

	@Data
	public static class PrioritySO {
		private String description;
		private String iconUrl;
		private String name;
		private String self;
		private String statusColor;

	}

}