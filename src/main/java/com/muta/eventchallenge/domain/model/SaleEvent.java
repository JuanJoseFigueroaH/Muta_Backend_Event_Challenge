package com.muta.eventchallenge.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "sale_events")
@DiscriminatorValue("SALE")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SaleEvent extends OperationalEvent {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "sold_quantity", nullable = false, precision = 19, scale = 4)
    private BigDecimal soldQuantity;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal unitPrice;

    @Override
    public InventoryImpact calculateInventoryImpact() {
        return InventoryImpact.builder()
                .warehouseId(getWarehouse().getId())
                .materialId(getMaterial().getId())
                .quantity(soldQuantity)
                .impactType(ImpactType.OUT)
                .build();
    }
}
