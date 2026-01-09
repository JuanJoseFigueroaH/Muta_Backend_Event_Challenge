package com.muta.eventchallenge.domain.model;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class InventoryImpact {
    Long warehouseId;
    Long materialId;
    BigDecimal quantity;
    ImpactType impactType;
    Long sourceWarehouseId;
    Long targetWarehouseId;
}
