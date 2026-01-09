package com.muta.eventchallenge.domain.port.output;

import com.muta.eventchallenge.domain.model.InventorySnapshot;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface InventoryQueryRepository {
    Flux<InventorySnapshot> calculateInventory(Long licenseId, Long warehouseId, Long materialId);
    Mono<InventorySnapshot> getInventoryForWarehouseAndMaterial(Long licenseId, Long warehouseId, Long materialId);
}
