CREATE TABLE IF NOT EXISTS jira_connection(
    connection_id VARCHAR(255) PRIMARY KEY,
    connection_name VARCHAR(255),
    source_jira_url VARCHAR(255),
    source_jira_user_email VARCHAR(255),
    source_jira_api_token VARCHAR(512),
    destination_jira_url VARCHAR(255),
    destination_user_jira_email VARCHAR(255),
    destination_api_jira_token VARCHAR(512),
    created_date TIMESTAMP,
    region VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS sync_project (
    project_id SERIAL PRIMARY KEY,
    source_project_name VARCHAR(255),
    source_project_id BIGINT,
    destination_project_name VARCHAR(255),
    destination_project_id BIGINT,
    connection_id BIGINT
);
