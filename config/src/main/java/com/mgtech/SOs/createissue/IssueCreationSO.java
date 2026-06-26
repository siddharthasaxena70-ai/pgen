package com.mgtech.SOs.createissue;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IssueCreationSO {

	@JsonProperty("fields")
	private IssueCreationFieldsSO fields;

	public IssueCreationFieldsSO getFields() {
		return fields;
	}

	public void setFields(IssueCreationFieldsSO fields) {
		this.fields = fields;
	}

	@Override
	public String toString() {
		return "IssueCreationSO [fields=" + fields + "]";
	}

}