package com.muta.eventchallenge.infrastructure.adapter.input.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "Error response")
public class ErrorResponseDTO {
    
    @Schema(description = "Error timestamp", example = "2024-01-13T10:30:00")
    private LocalDateTime timestamp;
    
    @Schema(description = "HTTP status code", example = "400")
    private int status;
    
    @Schema(description = "Error message", example = "Validation failed")
    private String message;
    
    @Schema(description = "Request path", example = "/api/events")
    private String path;
    
    @Schema(description = "Validation errors")
    private List<String> errors;
}
