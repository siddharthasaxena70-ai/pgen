package com.mgtech.dto.jira;

import java.util.Objects;

import lombok.Data;

@Data
public class WorkflowResponseSO {

	private String name;
	private String description;
	private Integer steps;
	private Boolean defaultWorkflow;
	private String lastModifiedDate;
	private String lastModifiedUser;
	private String lastModifiedUserAccountId;
	private JiraWorkflowScope scope;

	public WorkflowResponseSO() {
	}

	public WorkflowResponseSO(String name, String description, Integer steps, Boolean defaultWorkflow,
			String lastModifiedDate, String lastModifiedUser, String lastModifiedUserAccountId,
			JiraWorkflowScope scope) {
		this.name = name;
		this.description = description;
		this.steps = steps;
		this.defaultWorkflow = defaultWorkflow;
		this.lastModifiedDate = lastModifiedDate;
		this.lastModifiedUser = lastModifiedUser;
		this.lastModifiedUserAccountId = lastModifiedUserAccountId;
		this.scope = scope;
	}

	@Override
	public String toString() {
		return "JiraWorkflow{" + "name='" + name + '\'' + ", description='" + description + '\'' + ", steps=" + steps
				+ ", defaultWorkflow=" + defaultWorkflow + ", lastModifiedDate='" + lastModifiedDate + '\''
				+ ", lastModifiedUser='" + lastModifiedUser + '\'' + ", lastModifiedUserAccountId='"
				+ lastModifiedUserAccountId + '\'' + ", scope=" + scope + '}';
	}

	@Override
	public int hashCode() {
		return Objects.hash(name);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		WorkflowResponseSO other = (WorkflowResponseSO) obj;
		return Objects.equals(name, other.name);
	}

}

@Data
class JiraWorkflowScope {

	private String type;
	private JiraWorkflowProject project;
}

@Data
class JiraWorkflowProject {

	private String id;
}