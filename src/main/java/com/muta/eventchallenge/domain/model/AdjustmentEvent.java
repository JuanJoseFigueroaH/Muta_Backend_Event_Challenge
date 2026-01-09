package com.muta.eventchallenge.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "adjustment_events")
@DiscriminatorValue("ADJUSTMENT")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdjustmentEvent extends OperationalEvent {

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Column(name = "adjusted_quantity", nullable = false, precision = 19, scale = 4)
    private BigDecimal adjustedQuantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "adjustment_type", nullable = false, length = 10)
    private AdjustmentType adjustmentType;

    @Override
    public InventoryImpact calculateInventoryImpact() {
        return InventoryImpact.builder()
                .warehouseId(getWarehouse().getId())
                .materialId(getMaterial().getId())
                .quantity(adjustedQuantity)
                .impactType(adjustmentType == AdjustmentType.IN ? ImpactType.IN : ImpactType.OUT)
                .build();
    }

    public enum AdjustmentType {
        IN, OUT
    }
}
