package com.mgtech.config;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.core.io.support.PropertySourceFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.util.Map;

@Slf4j
public class YamlPropertySourceFactory implements PropertySourceFactory {


    @Override
    public PropertySource<?> createPropertySource(String name, EncodedResource resource) throws IOException {
        Map<String, Object> yamlProperties = loadYamlIntoMap(resource);
        log.info("Loaded YAML properties {}: {}", resource.getResource().getFilename(), yamlProperties);
        return new MapPropertySource("yamlPropertySource", yamlProperties);
    }

    private Map<String, Object> loadYamlIntoMap(EncodedResource resource) throws IOException {
        Yaml yaml = new Yaml();
        Map<String, Object> object = yaml.load(resource.getInputStream());
        return object;
    }
}

