package com.muta.eventchallenge.application.service;

import com.muta.eventchallenge.application.exception.InvalidLicenseException;
import com.muta.eventchallenge.domain.model.*;
import com.muta.eventchallenge.domain.port.output.EventRepository;
import com.muta.eventchallenge.domain.port.output.LicenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventCommandServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private LicenseRepository licenseRepository;

    @Mock
    private EventValidationService validationService;

    @InjectMocks
    private EventCommandService eventCommandService;

    private CollectionEvent collectionEvent;
    private License license;

    @BeforeEach
    void setUp() {
        license = License.builder()
                .id(1L)
                .licenseCode("LIC-001")
                .companyName("Test Company")
                .isActive(true)
                .build();

        collectionEvent = CollectionEvent.builder()
                .license(license)
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .supplier(Supplier.builder().id(1L).build())
                .collectedQuantity(BigDecimal.valueOf(100))
                .createdBy("test-user")
                .eventTimestamp(LocalDateTime.now())
                .build();
    }

    @Test
    void createEvent_WithValidLicense_ShouldSucceed() {
        when(validationService.validateEvent(any())).thenReturn(Mono.just(collectionEvent));
        when(licenseRepository.isActive(anyLong())).thenReturn(Mono.just(true));
        when(eventRepository.save(any())).thenReturn(Mono.just(collectionEvent));

        StepVerifier.create(eventCommandService.createEvent(collectionEvent))
                .expectNext(collectionEvent)
                .verifyComplete();

        verify(validationService).validateEvent(collectionEvent);
        verify(licenseRepository).isActive(1L);
        verify(eventRepository).save(collectionEvent);
    }

    @Test
    void createEvent_WithInactiveLicense_ShouldFail() {
        when(validationService.validateEvent(any())).thenReturn(Mono.just(collectionEvent));
        when(licenseRepository.isActive(anyLong())).thenReturn(Mono.just(false));

        StepVerifier.create(eventCommandService.createEvent(collectionEvent))
                .expectError(InvalidLicenseException.class)
                .verify();

        verify(validationService).validateEvent(collectionEvent);
        verify(licenseRepository).isActive(1L);
        verify(eventRepository, never()).save(any());
    }

    @Test
    void createEvent_WithNonExistentLicense_ShouldFail() {
        when(validationService.validateEvent(any())).thenReturn(Mono.just(collectionEvent));
        when(licenseRepository.isActive(anyLong())).thenReturn(Mono.empty());

        StepVerifier.create(eventCommandService.createEvent(collectionEvent))
                .expectError(InvalidLicenseException.class)
                .verify();

        verify(validationService).validateEvent(collectionEvent);
        verify(licenseRepository).isActive(1L);
        verify(eventRepository, never()).save(any());
    }
}
