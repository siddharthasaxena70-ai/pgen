package com.mgtech.dto.jira;


import com.mgtech.annotation.ValidRegion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JiraConnectionRequestDTO {

    @NotBlank(message = "Connection Name shouldn't be NULL OR EMPTY")
    private String connectionName;
    @NotBlank(message = "Source Jira URL shouldn't be NULL OR EMPTY")
    private String sourceJiraUrl;
    @NotBlank(message = "Source Jira User Email shouldn't be NULL OR EMPTY")
    private String sourceJiraUserEmail;
    private String sourceJiraApiToken;
    @NotBlank(message = "Destination Jira URL shouldn't be NULL OR EMPTY")
    private String destinationJiraUrl;
    @NotBlank(message = "Destination User Jira Email shouldn't be NULL OR EMPTY")
    private String destinationUserJiraEmail;
    private String destinationApiJiraToken;
    @NotNull(message = "Region shouldn't be NULL and empty")
    @NotBlank(message = "Region shouldn't be NULL and empty")
    @ValidRegion(message = "Please provide a valid region")
    private String region;


    public JiraConnectionRequestDTO(JiraConnectionRequestDTO other) {
        this.connectionName = other.connectionName;
        this.sourceJiraUrl = other.sourceJiraUrl;
        this.sourceJiraUserEmail = other.sourceJiraUserEmail;
        this.sourceJiraApiToken = other.sourceJiraApiToken;
        this.destinationJiraUrl = other.destinationJiraUrl;
        this.destinationUserJiraEmail = other.destinationUserJiraEmail;
        this.destinationApiJiraToken = other.destinationApiJiraToken;
        this.region = other.region;
    }
}
