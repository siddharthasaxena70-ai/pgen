package com.mgtech.dto.jira;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JiraConnectionResponseDTO {

    private String connectionId;
    private String region;
    private String connectionName;
    private String sourceJiraUrl;
    private String sourceJiraUserEmail;
    private String destinationJiraUrl;
    private String destinationUserJiraEmail;
    private LocalDateTime createdDate;
}
