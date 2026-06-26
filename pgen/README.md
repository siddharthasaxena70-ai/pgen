# Pgen Service

This module contains the Pgen service, a Spring Boot 3 application built with WebFlux and reactive database access. It is configured for Jira-related integrations, JWT-based security, and PostgreSQL persistence via R2DBC.

## Overview

The service is implemented as a reactive Spring application and includes:

- Spring Boot 3.2.x
- Spring WebFlux for non-blocking APIs
- R2DBC with PostgreSQL
- JWT and Spring Security support
- YAML-based configuration for Jira, CORS, and region settings
- Scheduled processing support

## Project Structure

- src/main/java/com/mgtech: application entry point and service components
- src/main/resources/application.yml: main Spring configuration
- src/main/resources/jira.yml: Jira-related settings
- src/main/resources/cors-config.yml: CORS configuration
- src/main/resources/regions.yml: region configuration

## Prerequisites

- Java 17 or newer
- PostgreSQL running locally
- Maven or the provided Maven wrapper

## Configuration

The service reads its core configuration from [src/main/resources/application.yml](src/main/resources/application.yml). Update the PostgreSQL connection details before running locally:

```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/jiradb
    username: postgres
    password: sidd
```

You may also need to review the YAML files under src/main/resources for environment-specific settings.

## Build

From the pgen module directory, run:

```bash
./mvnw clean package
```

## Run

Start the application with:

```bash
./mvnw spring-boot:run
```

## Notes

- The application main class is com.mgtech.PgenConnetionsApplication.
- The service name is configured as JIRA-CONNECTIONS in the application configuration.
- If you are using a different database or credentials, update the relevant settings in application.yml before starting the service.
