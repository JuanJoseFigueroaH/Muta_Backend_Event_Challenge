package com.muta.eventchallenge.infrastructure.adapter.output.persistence;

import com.muta.eventchallenge.domain.model.OperationalEvent;
import com.muta.eventchallenge.domain.port.output.EventRepository;
import com.muta.eventchallenge.infrastructure.adapter.output.persistence.jpa.JpaOperationalEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
@RequiredArgsConstructor
public class EventRepositoryAdapter implements EventRepository {

    private final JpaOperationalEventRepository jpaRepository;

    @Override
    public Mono<OperationalEvent> save(OperationalEvent event) {
        return Mono.fromCallable(() -> jpaRepository.save(event))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<OperationalEvent> findById(Long id) {
        return Mono.fromCallable(() -> jpaRepository.findById(id))
                .flatMap(optional -> optional.map(Mono::just).orElseGet(Mono::empty))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<OperationalEvent> findByLicenseId(Long licenseId) {
        return Mono.fromCallable(() -> jpaRepository.findByLicenseId(licenseId))
                .flatMapMany(Flux::fromIterable)
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<OperationalEvent> findAll() {
        return Mono.fromCallable(jpaRepository::findAll)
                .flatMapMany(Flux::fromIterable)
                .subscribeOn(Schedulers.boundedElastic());
    }
}
