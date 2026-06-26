package com.mgtech.repo;

import com.mgtech.entity.JiraConnection;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface JiraConnectionRepo extends R2dbcRepository<JiraConnection, String> {



    @Query("SELECT * FROM jira_connection LIMIT :#{#pageable.pageSize} OFFSET :#{#pageable.offset}")
    Flux<JiraConnection> findAll(Pageable pageable);

    @Query("SELECT * FROM jira_connection WHERE connection_id = :connectionId")
    Mono<JiraConnection> findByConnectionId(String connectionId);

    @Query("DELETE FROM jira_connection WHERE connection_id = :connectionId")
    Mono<Void> deleteByConnectionId(String connectionId);


}
