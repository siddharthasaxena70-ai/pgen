package com.mgtech.SOs.getissue.ResponseSO;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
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
	@ToString
	public static class Scope {
		private String type;
		private Project project;

		@Data
		@ToString
		public static class Project {
			private String id;

		}
	}
}