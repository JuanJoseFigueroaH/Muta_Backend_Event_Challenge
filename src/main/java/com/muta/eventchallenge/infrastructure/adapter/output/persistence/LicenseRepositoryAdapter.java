package com.muta.eventchallenge.infrastructure.adapter.output.persistence;

import com.muta.eventchallenge.domain.model.License;
import com.muta.eventchallenge.domain.port.output.LicenseRepository;
import com.muta.eventchallenge.infrastructure.adapter.output.persistence.jpa.JpaLicenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
@RequiredArgsConstructor
public class LicenseRepositoryAdapter implements LicenseRepository {

    private final JpaLicenseRepository jpaRepository;

    @Override
    public Mono<License> findById(Long id) {
        return Mono.fromCallable(() -> jpaRepository.findById(id))
                .flatMap(optional -> optional.map(Mono::just).orElseGet(Mono::empty))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<License> findByLicenseCode(String licenseCode) {
        return Mono.fromCallable(() -> jpaRepository.findByLicenseCode(licenseCode))
                .flatMap(optional -> optional.map(Mono::just).orElseGet(Mono::empty))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        return Mono.fromCallable(() -> jpaRepository.existsById(id))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Boolean> isActive(Long id) {
        return findById(id)
                .map(License::getIsActive)
                .defaultIfEmpty(false);
    }
}
