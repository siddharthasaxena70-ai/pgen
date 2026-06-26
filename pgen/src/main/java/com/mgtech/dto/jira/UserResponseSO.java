package com.mgtech.dto.jira;

import lombok.Data;

@Data
public class UserResponseSO {

	private String id;
	private String self;
	private String accountId;
	private String accountType;
	private String emailAddress;
	private String displayName;
	private boolean active;

}
