package com.muta.eventchallenge.infrastructure.adapter.input.rest.controller;

import com.muta.eventchallenge.domain.port.input.QueryInventoryUseCase;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.dto.InventoryResponseDTO;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.mapper.EventMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory", description = "Inventory query API")
public class InventoryController {

    private final QueryInventoryUseCase queryInventoryUseCase;
    private final EventMapper eventMapper;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Get current inventory",
            description = "Calculates and returns the current inventory based on all operational events. " +
                         "Supports filtering by license, warehouse, and/or material. " +
                         "Uses the optimized SQL function for efficient calculation."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Inventory retrieved successfully",
                    content = @Content(schema = @Schema(implementation = InventoryResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Service temporarily unavailable (circuit breaker open)"
            )
    })
    public Flux<InventoryResponseDTO> getInventory(
            @Parameter(description = "License ID filter") @RequestParam(required = false) Long licenseId,
            @Parameter(description = "Warehouse ID filter") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "Material ID filter") @RequestParam(required = false) Long materialId
    ) {
        log.info("Querying inventory - License: {}, Warehouse: {}, Material: {}", 
                licenseId, warehouseId, materialId);
        
        return queryInventoryUseCase.getInventory(licenseId, warehouseId, materialId)
                .map(eventMapper::toDTO)
                .doOnComplete(() -> log.info("Inventory query completed"))
                .doOnError(error -> log.error("Error querying inventory: {}", error.getMessage()));
    }
}
