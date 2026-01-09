package com.muta.eventchallenge.infrastructure.adapter.input.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "Inventory snapshot response")
public class InventoryResponseDTO {
    
    @Schema(description = "License identifier", example = "1")
    private Long licenseId;
    
    @Schema(description = "Warehouse identifier", example = "1")
    private Long warehouseId;
    
    @Schema(description = "Material identifier", example = "1")
    private Long materialId;
    
    @Schema(description = "Current quantity", example = "150.75")
    private BigDecimal currentQuantity;
    
    @Schema(description = "License name", example = "EcoRecycle Corp")
    private String licenseName;
    
    @Schema(description = "Warehouse name", example = "Central Warehouse")
    private String warehouseName;
    
    @Schema(description = "Material name", example = "Plastic PET")
    private String materialName;
}
