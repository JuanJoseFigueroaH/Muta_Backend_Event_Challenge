package com.muta.eventchallenge.infrastructure.adapter.output.persistence.r2dbc;

import com.muta.eventchallenge.domain.model.InventorySnapshot;
import com.muta.eventchallenge.domain.port.output.InventoryQueryRepository;
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class R2dbcInventoryRepository implements InventoryQueryRepository {

    private final DatabaseClient databaseClient;

    @Override
    public Flux<InventorySnapshot> calculateInventory(Long licenseId, Long warehouseId, Long materialId) {
        String sql = "SELECT * FROM calculate_inventory(:licenseId, :warehouseId, :materialId)";
        
        return databaseClient.sql(sql)
                .bind("licenseId", licenseId)
                .bind("warehouseId", warehouseId)
                .bind("materialId", materialId)
                .map(this::mapRowToInventorySnapshot)
                .all()
                .doOnSubscribe(s -> log.debug("Executing inventory calculation query"))
                .doOnComplete(() -> log.debug("Inventory calculation query completed"));
    }

    @Override
    public Mono<InventorySnapshot> getInventoryForWarehouseAndMaterial(Long licenseId, Long warehouseId, Long materialId) {
        return calculateInventory(licenseId, warehouseId, materialId)
                .next();
    }

    private InventorySnapshot mapRowToInventorySnapshot(Row row, RowMetadata metadata) {
        return InventorySnapshot.builder()
                .licenseId(row.get("license_id", Long.class))
                .warehouseId(row.get("warehouse_id", Long.class))
                .materialId(row.get("material_id", Long.class))
                .currentQuantity(row.get("current_quantity", BigDecimal.class))
                .build();
    }
}
