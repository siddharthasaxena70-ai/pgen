package com.mgtech.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "spring.webflux.cors")
//@PropertySource(value = "classpath:cors-config.yml", factory = YamlPropertySourceFactory.class)
public class CorsProperties {

    @Getter
    @Setter
    private List<String> allowedOrigins;
    @Getter
    @Setter
    private List<String> allowedMethods;
    @Getter
    @Setter
    private List<String> allowedHeaders;
    @Getter
    @Setter
    private Boolean allowCredentials;


}
