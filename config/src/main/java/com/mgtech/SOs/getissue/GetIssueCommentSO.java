package com.mgtech.SOs.getissue;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GetIssueCommentSO {
	@JsonProperty("comments")
	private List<GetIssueCommentItems> comments;

	public List<GetIssueCommentItems> getComments() {
		return comments;
	}

	public void setComments(List<GetIssueCommentItems> comments) {
		this.comments = comments;
	}

}
