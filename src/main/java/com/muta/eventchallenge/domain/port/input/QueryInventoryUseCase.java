package com.muta.eventchallenge.domain.port.input;

import com.muta.eventchallenge.domain.model.InventorySnapshot;
import reactor.core.publisher.Flux;

public interface QueryInventoryUseCase {
    Flux<InventorySnapshot> getInventory(Long licenseId, Long warehouseId, Long materialId);
}
