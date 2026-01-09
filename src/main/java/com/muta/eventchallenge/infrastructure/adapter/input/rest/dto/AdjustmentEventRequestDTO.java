package com.muta.eventchallenge.infrastructure.adapter.input.rest.dto;

import com.muta.eventchallenge.domain.model.AdjustmentEvent;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Adjustment event request")
public class AdjustmentEventRequestDTO extends EventRequestDTO {
    
    @NotBlank(message = "Reason is required")
    @Schema(description = "Reason for adjustment", example = "Inventory correction")
    private String reason;
    
    @NotNull(message = "Adjusted quantity is required")
    @Positive(message = "Adjusted quantity must be positive")
    @Schema(description = "Quantity adjusted", example = "10.00")
    private BigDecimal adjustedQuantity;
    
    @NotNull(message = "Adjustment type is required")
    @Schema(description = "Adjustment type (IN or OUT)", example = "IN")
    private AdjustmentEvent.AdjustmentType adjustmentType;
}
