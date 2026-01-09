package com.muta.eventchallenge.domain.port.output;

import com.muta.eventchallenge.domain.model.License;
import reactor.core.publisher.Mono;

public interface LicenseRepository {
    Mono<License> findById(Long id);
    Mono<License> findByLicenseCode(String licenseCode);
    Mono<Boolean> existsById(Long id);
    Mono<Boolean> isActive(Long id);
}
