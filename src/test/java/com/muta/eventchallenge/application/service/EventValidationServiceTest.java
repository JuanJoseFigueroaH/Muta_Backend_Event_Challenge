package com.muta.eventchallenge.application.service;

import com.muta.eventchallenge.application.exception.ValidationException;
import com.muta.eventchallenge.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

class EventValidationServiceTest {

    private EventValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new EventValidationService();
    }

    @Test
    void validateCollectionEvent_WithValidData_ShouldSucceed() {
        CollectionEvent event = CollectionEvent.builder()
                .license(License.builder().id(1L).build())
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .supplier(Supplier.builder().id(1L).build())
                .collectedQuantity(BigDecimal.valueOf(100))
                .createdBy("test-user")
                .eventTimestamp(LocalDateTime.now())
                .build();

        StepVerifier.create(validationService.validateEvent(event))
                .expectNext(event)
                .verifyComplete();
    }

    @Test
    void validateCollectionEvent_WithoutSupplier_ShouldFail() {
        CollectionEvent event = CollectionEvent.builder()
                .license(License.builder().id(1L).build())
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .collectedQuantity(BigDecimal.valueOf(100))
                .createdBy("test-user")
                .build();

        StepVerifier.create(validationService.validateEvent(event))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void validateCollectionEvent_WithNegativeQuantity_ShouldFail() {
        CollectionEvent event = CollectionEvent.builder()
                .license(License.builder().id(1L).build())
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .supplier(Supplier.builder().id(1L).build())
                .collectedQuantity(BigDecimal.valueOf(-10))
                .createdBy("test-user")
                .build();

        StepVerifier.create(validationService.validateEvent(event))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void validateTransferEvent_WithSameSourceAndTarget_ShouldFail() {
        TransferEvent event = TransferEvent.builder()
                .license(License.builder().id(1L).build())
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .sourceWarehouse(Warehouse.builder().id(1L).build())
                .targetWarehouse(Warehouse.builder().id(1L).build())
                .transferredQuantity(BigDecimal.valueOf(50))
                .createdBy("test-user")
                .build();

        StepVerifier.create(validationService.validateEvent(event))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void validateSaleEvent_WithValidData_ShouldSucceed() {
        SaleEvent event = SaleEvent.builder()
                .license(License.builder().id(1L).build())
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .customer(Customer.builder().id(1L).build())
                .soldQuantity(BigDecimal.valueOf(75))
                .unitPrice(BigDecimal.valueOf(25.50))
                .createdBy("test-user")
                .build();

        StepVerifier.create(validationService.validateEvent(event))
                .expectNext(event)
                .verifyComplete();
    }

    @Test
    void validateAdjustmentEvent_WithoutReason_ShouldFail() {
        AdjustmentEvent event = AdjustmentEvent.builder()
                .license(License.builder().id(1L).build())
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .adjustedQuantity(BigDecimal.valueOf(10))
                .adjustmentType(AdjustmentEvent.AdjustmentType.IN)
                .createdBy("test-user")
                .build();

        StepVerifier.create(validationService.validateEvent(event))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void validateEvent_WithoutLicense_ShouldFail() {
        CollectionEvent event = CollectionEvent.builder()
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .supplier(Supplier.builder().id(1L).build())
                .collectedQuantity(BigDecimal.valueOf(100))
                .createdBy("test-user")
                .build();

        StepVerifier.create(validationService.validateEvent(event))
                .expectError(ValidationException.class)
                .verify();
    }
}
