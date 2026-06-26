package com.mgtech.dto.jira;

import lombok.Data;

@Data
public class IssueTypeSO {
	private String self;
	private String id;
	private String description;
	private String iconUrl;
	private String name;
	private String untranslatedName;
	private boolean subtask;
	private int avatarId;
	private int hierarchyLevel;
	private Scope scope;

	@Data
	public static class Scope {
		private String type;
		private Project project;

		@Data
		public static class Project {
			private String id;

		}
	}
}