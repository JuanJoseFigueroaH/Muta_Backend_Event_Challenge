package com.muta.eventchallenge.infrastructure.adapter.output.persistence.jpa;

import com.muta.eventchallenge.domain.model.License;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaLicenseRepository extends JpaRepository<License, Long> {
    Optional<License> findByLicenseCode(String licenseCode);
}
