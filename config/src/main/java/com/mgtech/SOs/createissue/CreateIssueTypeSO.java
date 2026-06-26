package com.mgtech.SOs.createissue;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateIssueTypeSO {

	@JsonProperty("name")
	private String name;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		return "CreateIssueTypeSO [name=" + name + "]";
	}

}
