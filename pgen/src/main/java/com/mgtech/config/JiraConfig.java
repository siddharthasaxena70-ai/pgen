package com.mgtech.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JiraConfig {

    private final JiraProperties jiraProperties;

    public JiraConfig(JiraProperties jiraProperties) {
        this.jiraProperties = jiraProperties;
    }

    @Bean
    public String permissionsEndpoint() {
        return jiraProperties.getPermissionsEndpoint();
    }
}