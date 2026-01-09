package com.muta.eventchallenge.application.service;

import com.muta.eventchallenge.application.exception.InvalidLicenseException;
import com.muta.eventchallenge.domain.model.OperationalEvent;
import com.muta.eventchallenge.domain.port.input.CreateEventUseCase;
import com.muta.eventchallenge.domain.port.output.EventRepository;
import com.muta.eventchallenge.domain.port.output.LicenseRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventCommandService implements CreateEventUseCase {

    private final EventRepository eventRepository;
    private final LicenseRepository licenseRepository;
    private final EventValidationService validationService;

    @Override
    @Transactional
    @CircuitBreaker(name = "eventService", fallbackMethod = "createEventFallback")
    public Mono<OperationalEvent> createEvent(OperationalEvent event) {
        log.info("Creating event of type: {}", event.getClass().getSimpleName());
        
        return validationService.validateEvent(event)
                .flatMap(validEvent -> validateLicense(validEvent.getLicense().getId())
                        .flatMap(isValid -> {
                            if (!isValid) {
                                return Mono.error(new InvalidLicenseException(
                                        "License " + validEvent.getLicense().getId() + " is not active or does not exist"));
                            }
                            return eventRepository.save(validEvent);
                        }))
                .doOnSuccess(savedEvent -> log.info("Event created successfully with ID: {}", savedEvent.getId()))
                .doOnError(error -> log.error("Error creating event: {}", error.getMessage()));
    }

    private Mono<Boolean> validateLicense(Long licenseId) {
        return licenseRepository.isActive(licenseId)
                .defaultIfEmpty(false);
    }

    private Mono<OperationalEvent> createEventFallback(OperationalEvent event, Exception ex) {
        log.error("Circuit breaker activated for event creation. Error: {}", ex.getMessage());
        return Mono.error(new RuntimeException("Service temporarily unavailable. Please try again later.", ex));
    }
}
