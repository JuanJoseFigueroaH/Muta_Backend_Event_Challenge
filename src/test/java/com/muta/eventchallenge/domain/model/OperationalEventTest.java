package com.muta.eventchallenge.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class OperationalEventTest {

    @Test
    void collectionEvent_ShouldCalculateInImpact() {
        CollectionEvent event = CollectionEvent.builder()
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .collectedQuantity(BigDecimal.valueOf(100))
                .build();

        InventoryImpact impact = event.calculateInventoryImpact();

        assertThat(impact.getImpactType()).isEqualTo(ImpactType.IN);
        assertThat(impact.getQuantity()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(impact.getWarehouseId()).isEqualTo(1L);
        assertThat(impact.getMaterialId()).isEqualTo(1L);
    }

    @Test
    void saleEvent_ShouldCalculateOutImpact() {
        SaleEvent event = SaleEvent.builder()
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .soldQuantity(BigDecimal.valueOf(50))
                .build();

        InventoryImpact impact = event.calculateInventoryImpact();

        assertThat(impact.getImpactType()).isEqualTo(ImpactType.OUT);
        assertThat(impact.getQuantity()).isEqualByComparingTo(BigDecimal.valueOf(50));
    }

    @Test
    void transferEvent_ShouldCalculateTransferImpact() {
        TransferEvent event = TransferEvent.builder()
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .sourceWarehouse(Warehouse.builder().id(1L).build())
                .targetWarehouse(Warehouse.builder().id(2L).build())
                .transferredQuantity(BigDecimal.valueOf(30))
                .build();

        InventoryImpact impact = event.calculateInventoryImpact();

        assertThat(impact.getImpactType()).isEqualTo(ImpactType.TRANSFER);
        assertThat(impact.getQuantity()).isEqualByComparingTo(BigDecimal.valueOf(30));
        assertThat(impact.getSourceWarehouseId()).isEqualTo(1L);
        assertThat(impact.getTargetWarehouseId()).isEqualTo(2L);
    }

    @Test
    void adjustmentEvent_WithInType_ShouldCalculateInImpact() {
        AdjustmentEvent event = AdjustmentEvent.builder()
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .adjustedQuantity(BigDecimal.valueOf(10))
                .adjustmentType(AdjustmentEvent.AdjustmentType.IN)
                .build();

        InventoryImpact impact = event.calculateInventoryImpact();

        assertThat(impact.getImpactType()).isEqualTo(ImpactType.IN);
        assertThat(impact.getQuantity()).isEqualByComparingTo(BigDecimal.valueOf(10));
    }

    @Test
    void adjustmentEvent_WithOutType_ShouldCalculateOutImpact() {
        AdjustmentEvent event = AdjustmentEvent.builder()
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .adjustedQuantity(BigDecimal.valueOf(10))
                .adjustmentType(AdjustmentEvent.AdjustmentType.OUT)
                .build();

        InventoryImpact impact = event.calculateInventoryImpact();

        assertThat(impact.getImpactType()).isEqualTo(ImpactType.OUT);
        assertThat(impact.getQuantity()).isEqualByComparingTo(BigDecimal.valueOf(10));
    }
}
