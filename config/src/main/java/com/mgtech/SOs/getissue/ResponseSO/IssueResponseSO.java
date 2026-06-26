package com.mgtech.SOs.getissue.ResponseSO;

import com.mgtech.SOs.JiraIdResource;

public class IssueResponseSO extends JiraIdResource {
	private String key;

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	@Override
	public String toString() {
		return "IssueResponseSO [key=" + key + "]";
	}
}
