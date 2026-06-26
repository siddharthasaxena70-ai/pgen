package com.mgtech.dto.jira;

import java.util.List;

import lombok.Data;

@Data
public class ProjectReponseSO {
	private int maxResults;
	private int startAt;
	private int total;
	private boolean isLast;
	private List<Project> values;

	@Data
	public static class Project {
		private String self;
		private String id;
		private String key;
		private String name;
		private String projectTypeKey;
		private boolean simplified;
		private String style;
		private boolean isPrivate;
		private String entityId;
		private String uuid;

	}
}