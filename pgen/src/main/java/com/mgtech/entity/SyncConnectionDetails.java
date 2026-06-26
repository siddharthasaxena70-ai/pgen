package com.mgtech.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.Setter;

@Table("sync_connection_details")
public class SyncConnectionDetails {

	@Id
	private Long id;

	@Getter
	@Setter
	private String connectionName;

	@Getter
	@Setter
	private Long connectionUserId;

	@Transient
	@Getter
	@Setter
	private SyncProjectConnectionDetails projects;

}
