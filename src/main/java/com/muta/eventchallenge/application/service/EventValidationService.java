package com.muta.eventchallenge.application.service;

import com.muta.eventchallenge.application.exception.ValidationException;
import com.muta.eventchallenge.domain.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Service
@Slf4j
public class EventValidationService {

    public Mono<OperationalEvent> validateEvent(OperationalEvent event) {
        return Mono.just(event)
                .flatMap(this::validateCommonFields)
                .flatMap(this::validateSpecificFields);
    }

    private Mono<OperationalEvent> validateCommonFields(OperationalEvent event) {
        if (event.getLicense() == null || event.getLicense().getId() == null) {
            return Mono.error(new ValidationException("License is required"));
        }
        if (event.getWarehouse() == null || event.getWarehouse().getId() == null) {
            return Mono.error(new ValidationException("Warehouse is required"));
        }
        if (event.getMaterial() == null || event.getMaterial().getId() == null) {
            return Mono.error(new ValidationException("Material is required"));
        }
        if (event.getCreatedBy() == null || event.getCreatedBy().trim().isEmpty()) {
            return Mono.error(new ValidationException("Created by is required"));
        }
        return Mono.just(event);
    }

    private Mono<OperationalEvent> validateSpecificFields(OperationalEvent event) {
        if (event instanceof CollectionEvent collectionEvent) {
            return validateCollectionEvent(collectionEvent).cast(OperationalEvent.class);
        } else if (event instanceof TransferEvent transferEvent) {
            return validateTransferEvent(transferEvent).cast(OperationalEvent.class);
        } else if (event instanceof SaleEvent saleEvent) {
            return validateSaleEvent(saleEvent).cast(OperationalEvent.class);
        } else if (event instanceof AdjustmentEvent adjustmentEvent) {
            return validateAdjustmentEvent(adjustmentEvent).cast(OperationalEvent.class);
        }
        return Mono.error(new ValidationException("Unknown event type"));
    }

    private Mono<CollectionEvent> validateCollectionEvent(CollectionEvent event) {
        if (event.getSupplier() == null || event.getSupplier().getId() == null) {
            return Mono.error(new ValidationException("Supplier is required for collection events"));
        }
        if (event.getCollectedQuantity() == null || event.getCollectedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return Mono.error(new ValidationException("Collected quantity must be greater than zero"));
        }
        return Mono.just(event);
    }

    private Mono<TransferEvent> validateTransferEvent(TransferEvent event) {
        if (event.getSourceWarehouse() == null || event.getSourceWarehouse().getId() == null) {
            return Mono.error(new ValidationException("Source warehouse is required for transfer events"));
        }
        if (event.getTargetWarehouse() == null || event.getTargetWarehouse().getId() == null) {
            return Mono.error(new ValidationException("Target warehouse is required for transfer events"));
        }
        if (event.getSourceWarehouse().getId().equals(event.getTargetWarehouse().getId())) {
            return Mono.error(new ValidationException("Source and target warehouses must be different"));
        }
        if (event.getTransferredQuantity() == null || event.getTransferredQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return Mono.error(new ValidationException("Transferred quantity must be greater than zero"));
        }
        return Mono.just(event);
    }

    private Mono<SaleEvent> validateSaleEvent(SaleEvent event) {
        if (event.getCustomer() == null || event.getCustomer().getId() == null) {
            return Mono.error(new ValidationException("Customer is required for sale events"));
        }
        if (event.getSoldQuantity() == null || event.getSoldQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return Mono.error(new ValidationException("Sold quantity must be greater than zero"));
        }
        if (event.getUnitPrice() == null || event.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            return Mono.error(new ValidationException("Unit price must be zero or greater"));
        }
        return Mono.just(event);
    }

    private Mono<AdjustmentEvent> validateAdjustmentEvent(AdjustmentEvent event) {
        if (event.getReason() == null || event.getReason().trim().isEmpty()) {
            return Mono.error(new ValidationException("Reason is required for adjustment events"));
        }
        if (event.getAdjustedQuantity() == null || event.getAdjustedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return Mono.error(new ValidationException("Adjusted quantity must be greater than zero"));
        }
        if (event.getAdjustmentType() == null) {
            return Mono.error(new ValidationException("Adjustment type is required"));
        }
        return Mono.just(event);
    }
}
