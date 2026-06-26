package com.mgtech.SOs.getissue;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GetIssuePrioritySO {

	@JsonProperty("iconUrl")
	private String iconUrl;

	@JsonProperty("name")
	private String name;

	@JsonProperty("id")
	private String id;

	public String getIconUrl() {
		return iconUrl;
	}

	public void setIconUrl(String iconUrl) {
		this.iconUrl = iconUrl;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}
}
