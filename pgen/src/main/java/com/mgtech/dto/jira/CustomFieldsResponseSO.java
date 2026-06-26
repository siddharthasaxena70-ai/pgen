package com.mgtech.dto.jira;

import java.util.List;

import lombok.Data;

@Data
public class CustomFieldsResponseSO {
	private boolean isLast;
	private int maxResults;
	private int startAt;
	private int total;
	private List<Value> values;
}

@Data
class Value {
	private String id;
	private String name;
	private Schema schema;
	private String description;
	private String key;
	private String stableId;
	private boolean isLocked;
	private String searcherKey;
	private int screensCount;
	private int contextsCount;
	private Integer projectsCount; // Nullable field
	private LastUsed lastUsed;
}

@Data
class Schema {
	private String custom;
	private int customId;
	private String items;
	private String type;

}

@Data
class LastUsed {
	private String type;
	private String value;
}
