package com.mgtech.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "app")
@PropertySource(value = "classpath:regions.yml", factory = YamlPropertySourceFactory.class)
public class RegionsProperties {

    private List<String> validRegions;

    public List<String> getValidRegions() {
        return validRegions;
    }

    public void setValidRegions(List<String> validRegions) {
        this.validRegions = validRegions;
    }
}