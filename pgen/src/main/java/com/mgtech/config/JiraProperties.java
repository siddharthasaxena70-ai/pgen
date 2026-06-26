package com.mgtech.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jira.cloud")
//@PropertySource(value = "classpath:jira.yml", factory = YamlPropertySourceFactory.class)
public class JiraProperties {

    private String permissionsEndpoint;

    public String getPermissionsEndpoint() {
        return permissionsEndpoint;
    }

    public void setPermissionsEndpoint(String permissionsEndpoint) {
        this.permissionsEndpoint = permissionsEndpoint;
    }
}