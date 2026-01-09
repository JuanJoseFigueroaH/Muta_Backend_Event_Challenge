package com.muta.eventchallenge.domain.model;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class InventorySnapshot {
    Long licenseId;
    Long warehouseId;
    Long materialId;
    BigDecimal currentQuantity;
    String licenseName;
    String warehouseName;
    String materialName;
}
