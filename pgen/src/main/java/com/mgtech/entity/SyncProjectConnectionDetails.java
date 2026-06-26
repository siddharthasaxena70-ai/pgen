package com.mgtech.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@Table("sync_project")
public class SyncProjectConnectionDetails {

	@Id
	@Getter
	private Long projectId;

	@Getter
	@Setter
	@NotBlank(message = "Source Project Name can't be NULL OR EMPTY")
	private String sourceProjectName;

	@Getter
	@Setter
	@NotNull(message = "Source Project Id can't be NULL OR EMPTY")
	private Long sourceProjectId;

	@Getter
	@Setter
	@NotNull(message = "Destination Project Name can't be NULL OR EMPTY")
	private String destinationProjectName;

	@Getter
	@Setter
	@NotNull(message = "Destination Project Id can't be NULL OR EMPTY")
	private Long destinationProjectId;

	@Getter
	@Setter
	@NotBlank(message = "Connection Id shouldn't be NULL OR EMPTY")
	private String connectionId;

}
