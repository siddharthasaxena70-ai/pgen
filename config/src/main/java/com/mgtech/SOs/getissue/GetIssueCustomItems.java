package com.mgtech.SOs.getissue;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GetIssueCustomItems {
	@JsonProperty("type")
	private String type;

	@JsonProperty("content")
	private List<GetIssueCustomItems> contentList;

	@JsonProperty("attrs")
	private GetIssueCustomItemsAttrsSO attrs;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public List<GetIssueCustomItems> getContentList() {
		return contentList;
	}

	public void setContentList(List<GetIssueCustomItems> contentList) {
		this.contentList = contentList;
	}

	public GetIssueCustomItemsAttrsSO getAttrs() {
		return attrs;
	}

	public void setAttrs(GetIssueCustomItemsAttrsSO attrs) {
		this.attrs = attrs;
	}

}
