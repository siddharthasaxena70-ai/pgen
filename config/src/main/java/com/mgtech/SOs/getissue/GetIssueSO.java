package com.mgtech.SOs.getissue;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GetIssueSO {

	@JsonProperty("expand")
	private String expand;

	@JsonProperty("id")
	private String id;

	@JsonProperty("self")
	private String self;

	@JsonProperty("key")
	private String key;

	@JsonProperty("fields")
	private GetIssueFieldsSO fields;

	public String getExpand() {
		return expand;
	}

	public void setExpand(String expand) {
		this.expand = expand;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSelf() {
		return self;
	}

	public void setSelf(String self) {
		this.self = self;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public GetIssueFieldsSO getFields() {
		return fields;
	}

	public void setFields(GetIssueFieldsSO fields) {
		this.fields = fields;
	}

}