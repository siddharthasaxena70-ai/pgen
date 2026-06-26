package com.mgtech;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;

import com.mgtech.config.YamlPropertySourceFactory;

@SpringBootApplication
@PropertySource(value = { "classpath:regions.yml", "classpath:cors-config.yml",
		"classpath:jira.yml" }, factory = YamlPropertySourceFactory.class)
@EnableScheduling
@EnableWebFluxSecurity
public class PgenConnetionsApplication {

	public static void main(String[] args) {
		SpringApplication.run(PgenConnetionsApplication.class, args);
	}
}
