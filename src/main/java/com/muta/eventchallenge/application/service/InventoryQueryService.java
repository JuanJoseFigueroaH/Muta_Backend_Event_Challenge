package com.muta.eventchallenge.application.service;

import com.muta.eventchallenge.domain.model.InventorySnapshot;
import com.muta.eventchallenge.domain.port.input.QueryInventoryUseCase;
import com.muta.eventchallenge.domain.port.output.InventoryQueryRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryQueryService implements QueryInventoryUseCase {

    private final InventoryQueryRepository inventoryQueryRepository;

    @Override
    @Transactional(readOnly = true)
    @CircuitBreaker(name = "eventService", fallbackMethod = "getInventoryFallback")
    public Flux<InventorySnapshot> getInventory(Long licenseId, Long warehouseId, Long materialId) {
        log.info("Querying inventory - License: {}, Warehouse: {}, Material: {}", 
                licenseId, warehouseId, materialId);
        
        return inventoryQueryRepository.calculateInventory(licenseId, warehouseId, materialId)
                .doOnComplete(() -> log.info("Inventory query completed successfully"))
                .doOnError(error -> log.error("Error querying inventory: {}", error.getMessage()));
    }

    private Flux<InventorySnapshot> getInventoryFallback(Long licenseId, Long warehouseId, 
                                                         Long materialId, Exception ex) {
        log.error("Circuit breaker activated for inventory query. Error: {}", ex.getMessage());
        return Flux.error(new RuntimeException("Inventory service temporarily unavailable. Please try again later.", ex));
    }
}
