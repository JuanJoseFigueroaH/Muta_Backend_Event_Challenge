package com.muta.eventchallenge.domain.port.output;

import com.muta.eventchallenge.domain.model.OperationalEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EventRepository {
    Mono<OperationalEvent> save(OperationalEvent event);
    Mono<OperationalEvent> findById(Long id);
    Flux<OperationalEvent> findByLicenseId(Long licenseId);
    Flux<OperationalEvent> findAll();
}
