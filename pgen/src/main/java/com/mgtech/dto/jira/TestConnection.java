package com.mgtech.dto.jira;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestConnection {

    @NotBlank(message = "Jira URL shouldn't be NULL OR EMPTY")
    private String jiraUrl;
    @NotBlank(message = "Jira User Email shouldn't be NULL OR EMPTY")
    private String jiraUserEmail;
    @NotBlank(message = "Jira API Token shouldn't be NULL OR EMPTY")
    private String jiraApiToken;

}
