package com.muta.eventchallenge.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "collection_events")
@DiscriminatorValue("COLLECTION")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CollectionEvent extends OperationalEvent {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "collected_quantity", nullable = false, precision = 19, scale = 4)
    private BigDecimal collectedQuantity;

    @Override
    public InventoryImpact calculateInventoryImpact() {
        return InventoryImpact.builder()
                .warehouseId(getWarehouse().getId())
                .materialId(getMaterial().getId())
                .quantity(collectedQuantity)
                .impactType(ImpactType.IN)
                .build();
    }
}
