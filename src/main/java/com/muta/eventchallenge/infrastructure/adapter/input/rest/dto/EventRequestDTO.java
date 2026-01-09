package com.muta.eventchallenge.infrastructure.adapter.input.rest.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "eventType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CollectionEventRequestDTO.class, name = "COLLECTION"),
        @JsonSubTypes.Type(value = TransferEventRequestDTO.class, name = "TRANSFER"),
        @JsonSubTypes.Type(value = SaleEventRequestDTO.class, name = "SALE"),
        @JsonSubTypes.Type(value = AdjustmentEventRequestDTO.class, name = "ADJUSTMENT")
})
@Schema(description = "Base event request", discriminatorProperty = "eventType")
public abstract class EventRequestDTO {
    
    @NotNull(message = "License ID is required")
    @Schema(description = "License identifier", example = "1")
    private Long licenseId;
    
    @NotNull(message = "Warehouse ID is required")
    @Schema(description = "Warehouse identifier", example = "1")
    private Long warehouseId;
    
    @NotNull(message = "Material ID is required")
    @Schema(description = "Material identifier", example = "1")
    private Long materialId;
    
    @Schema(description = "Event timestamp", example = "2024-01-13T10:30:00")
    private LocalDateTime eventTimestamp;
    
    @NotNull(message = "Created by is required")
    @Schema(description = "User who created the event", example = "admin")
    private String createdBy;
}
