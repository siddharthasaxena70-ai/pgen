package com.mgtech.SOs;

import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang.builder.ToStringStyle;

public abstract class JiraResource {

	protected static final String JIRA_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";

	private String self;

	protected JiraResource() {
	}

	public void setSelf(String self) {
		this.self = self;
	}

	public String getSelf() {
		return self;
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE).append("self", self).toString();
	}
}
