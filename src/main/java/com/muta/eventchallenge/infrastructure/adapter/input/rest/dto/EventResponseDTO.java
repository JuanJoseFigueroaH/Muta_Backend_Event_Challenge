package com.muta.eventchallenge.infrastructure.adapter.input.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Event response")
public class EventResponseDTO {
    
    @Schema(description = "Event identifier", example = "1")
    private Long id;
    
    @Schema(description = "Event type", example = "COLLECTION")
    private String eventType;
    
    @Schema(description = "License identifier", example = "1")
    private Long licenseId;
    
    @Schema(description = "Warehouse identifier", example = "1")
    private Long warehouseId;
    
    @Schema(description = "Material identifier", example = "1")
    private Long materialId;
    
    @Schema(description = "Event timestamp", example = "2024-01-13T10:30:00")
    private LocalDateTime eventTimestamp;
    
    @Schema(description = "Created by", example = "admin")
    private String createdBy;
    
    @Schema(description = "Created at", example = "2024-01-13T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Additional event details")
    private Object details;
}
