package com.mgtech.SOs.getissue;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GetIssueFieldsSO {

	@JsonProperty("issuetype")
	private GetIssueTypeSO issuetype;

	@JsonProperty("priority")
	private GetIssuePrioritySO priority;

	@JsonProperty("comment")
	private GetIssueCommentSO comment;

	@JsonProperty("project")
	private GetIssueProjectSO project;

	@JsonProperty("description")
	private GetIssueDescription description;

	@JsonProperty("summary")
	private String summary;

	public GetIssueTypeSO getIssuetype() {
		return issuetype;
	}

	public void setIssuetype(GetIssueTypeSO issuetype) {
		this.issuetype = issuetype;
	}

	public GetIssuePrioritySO getPriority() {
		return priority;
	}

	public void setPriority(GetIssuePrioritySO priority) {
		this.priority = priority;
	}

	public GetIssueCommentSO getComment() {
		return comment;
	}

	public void setComment(GetIssueCommentSO comment) {
		this.comment = comment;
	}

	public GetIssueProjectSO getProject() {
		return project;
	}

	public void setProject(GetIssueProjectSO project) {
		this.project = project;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public GetIssueDescription getDescription() {
		return description;
	}

	public void setDescription(GetIssueDescription description) {
		this.description = description;
	}

}
