package com.muta.eventchallenge.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "transfer_events")
@DiscriminatorValue("TRANSFER")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TransferEvent extends OperationalEvent {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_warehouse_id", nullable = false)
    private Warehouse sourceWarehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_warehouse_id", nullable = false)
    private Warehouse targetWarehouse;

    @Column(name = "transferred_quantity", nullable = false, precision = 19, scale = 4)
    private BigDecimal transferredQuantity;

    @Override
    public InventoryImpact calculateInventoryImpact() {
        return InventoryImpact.builder()
                .warehouseId(getWarehouse().getId())
                .materialId(getMaterial().getId())
                .quantity(transferredQuantity)
                .impactType(ImpactType.TRANSFER)
                .sourceWarehouseId(sourceWarehouse.getId())
                .targetWarehouseId(targetWarehouse.getId())
                .build();
    }
}
