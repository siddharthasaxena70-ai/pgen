package com.mgtech.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@EqualsAndHashCode
@ToString
@Table("jira_connection")
public class JiraConnection {

    @Id
    @Getter
    private String connectionId;
    @Getter
    @Setter
    private String connectionName;
    @Getter
    @Setter
    private String sourceJiraUrl;
    @Getter
    @Setter
    private String sourceJiraUserEmail;
    @Getter
    @Setter
    private String sourceJiraApiToken;
    @Getter
    @Setter
    private String destinationJiraUrl;
    @Getter
    @Setter
    private String destinationUserJiraEmail;
    @Getter
    @Setter
    private String destinationApiJiraToken;
    @Getter
    @Setter
    private LocalDateTime createdDate;
    @Getter
    private final String region;

    public JiraConnection(String connectionId, String connectionName, String sourceJiraUrl, String sourceJiraUserEmail, String sourceJiraApiToken, String destinationJiraUrl, String destinationUserJiraEmail, String destinationApiJiraToken, String region) {
        this.connectionId = connectionId;
        this.connectionName = connectionName;
        this.sourceJiraUrl = sourceJiraUrl;
        this.sourceJiraUserEmail = sourceJiraUserEmail;
        this.sourceJiraApiToken = sourceJiraApiToken;
        this.destinationJiraUrl = destinationJiraUrl;
        this.destinationUserJiraEmail = destinationUserJiraEmail;
        this.destinationApiJiraToken = destinationApiJiraToken;
        this.region = region;
    }
    
    
}