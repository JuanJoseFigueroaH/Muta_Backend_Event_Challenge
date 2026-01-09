package com.muta.eventchallenge.infrastructure.adapter.input.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Sale event request")
public class SaleEventRequestDTO extends EventRequestDTO {
    
    @NotNull(message = "Customer ID is required")
    @Schema(description = "Customer identifier", example = "1")
    private Long customerId;
    
    @NotNull(message = "Sold quantity is required")
    @Positive(message = "Sold quantity must be positive")
    @Schema(description = "Quantity sold", example = "75.00")
    private BigDecimal soldQuantity;
    
    @NotNull(message = "Unit price is required")
    @PositiveOrZero(message = "Unit price must be zero or positive")
    @Schema(description = "Unit price", example = "25.50")
    private BigDecimal unitPrice;
}
