package com.mgtech.SOs.getissue;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GetIssueCommentItems {

	@JsonProperty("body")
	private GetIssueCommentItemBodySO body;

	public GetIssueCommentItemBodySO getBody() {
		return body;
	}

	public void setBody(GetIssueCommentItemBodySO body) {
		this.body = body;
	}

}
