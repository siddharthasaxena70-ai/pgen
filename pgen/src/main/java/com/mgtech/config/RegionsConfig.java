package com.mgtech.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Configuration
public class RegionsConfig {

    @SuppressWarnings("unchecked")
    @Bean
    public List<String> validRegions() throws IOException {
        Yaml yaml = new Yaml();
        try (InputStream inputStream = new ClassPathResource("regions.yml").getInputStream()) {
            Map<String, Object> yamlProperties = yaml.load(inputStream);
            Map<String, List<String>> appProperties = (Map<String, List<String>>) yamlProperties.get("app");
            return appProperties.get("valid-regions");
        }
    }
}