package com.mgtech.SOs.createissue;

import com.fasterxml.jackson.annotation.JsonProperty;

public class IssueCreationFieldsSO {

	@JsonProperty("issuetype")
	private CreateIssueTypeSO issuetype;

	@JsonProperty("project")
	private CreateIssueProjectSO project;

	@JsonProperty("summary")
	private String summary;

	@JsonProperty("description")
	private CreateIssueDescription description;

	public CreateIssueTypeSO getIssuetype() {
		return issuetype;
	}

	public void setIssuetype(CreateIssueTypeSO issuetype) {
		this.issuetype = issuetype;
	}

	public CreateIssueProjectSO getProject() {
		return project;
	}

	public void setProject(CreateIssueProjectSO project) {
		this.project = project;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public CreateIssueDescription getDescription() {
		return description;
	}

	public void setDescription(CreateIssueDescription description) {
		this.description = description;
	}

	@Override
	public String toString() {
		return "IssueCreationFieldsSO [issuetype=" + issuetype + ", project=" + project + ", summary=" + summary
				+ ", description=" + description + "]";
	}

}