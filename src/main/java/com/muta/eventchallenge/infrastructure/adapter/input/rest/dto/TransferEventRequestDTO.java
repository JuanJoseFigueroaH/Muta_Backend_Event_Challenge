package com.muta.eventchallenge.infrastructure.adapter.input.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Transfer event request")
public class TransferEventRequestDTO extends EventRequestDTO {
    
    @NotNull(message = "Source warehouse ID is required")
    @Schema(description = "Source warehouse identifier", example = "1")
    private Long sourceWarehouseId;
    
    @NotNull(message = "Target warehouse ID is required")
    @Schema(description = "Target warehouse identifier", example = "2")
    private Long targetWarehouseId;
    
    @NotNull(message = "Transferred quantity is required")
    @Positive(message = "Transferred quantity must be positive")
    @Schema(description = "Quantity transferred", example = "50.25")
    private BigDecimal transferredQuantity;
}
