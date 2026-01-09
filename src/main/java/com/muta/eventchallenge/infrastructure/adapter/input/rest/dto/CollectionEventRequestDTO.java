package com.muta.eventchallenge.infrastructure.adapter.input.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Collection event request")
public class CollectionEventRequestDTO extends EventRequestDTO {
    
    @NotNull(message = "Supplier ID is required")
    @Schema(description = "Supplier identifier", example = "1")
    private Long supplierId;
    
    @NotNull(message = "Collected quantity is required")
    @Positive(message = "Collected quantity must be positive")
    @Schema(description = "Quantity collected", example = "100.50")
    private BigDecimal collectedQuantity;
}
