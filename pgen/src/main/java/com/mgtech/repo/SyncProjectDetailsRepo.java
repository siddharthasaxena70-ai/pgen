package com.mgtech.repo;

import org.springframework.data.r2dbc.repository.R2dbcRepository;

import com.mgtech.entity.SyncProjectConnectionDetails;

import reactor.core.publisher.Mono;

public interface SyncProjectDetailsRepo extends R2dbcRepository<SyncProjectConnectionDetails, Long> {
	public Mono<Boolean> existsByConnectionId(String connectionId);

	public Mono<SyncProjectConnectionDetails> findByConnectionId(String conId);
}
