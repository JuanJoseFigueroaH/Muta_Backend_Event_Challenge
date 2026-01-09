package com.muta.eventchallenge.infrastructure.adapter.input.rest.controller;

import com.muta.eventchallenge.domain.port.input.CreateEventUseCase;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.dto.EventRequestDTO;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.dto.EventResponseDTO;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.mapper.EventMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Events", description = "Operational events API")
public class EventController {

    private final CreateEventUseCase createEventUseCase;
    private final EventMapper eventMapper;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create operational event",
            description = "Creates a new operational event (Collection, Transfer, Sale, or Adjustment). " +
                         "The event type is determined by the 'eventType' field in the request. " +
                         "The license is validated before creating the event.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EventRequestDTO.class),
                            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                                    name = "Adjustment Event Example",
                                    value = "{\n" +
                                            "  \"licenseId\": 1,\n" +
                                            "  \"warehouseId\": 1,\n" +
                                            "  \"materialId\": 1,\n" +
                                            "  \"eventTimestamp\": \"2024-01-09T03:28:00.000Z\",\n" +
                                            "  \"createdBy\": \"admin\",\n" +
                                            "  \"reason\": \"Inventory correction\",\n" +
                                            "  \"eventType\": \"ADJUSTMENT\",\n" +
                                            "  \"adjustedQuantity\": 10,\n" +
                                            "  \"adjustmentType\": \"IN\"\n" +
                                            "}"
                            )
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Event created successfully",
                    content = @Content(schema = @Schema(implementation = EventResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Business validation failed (e.g., invalid license)"
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Service temporarily unavailable (circuit breaker open)"
            )
    })
    public Mono<EventResponseDTO> createEvent(@Valid @RequestBody EventRequestDTO request) {
        log.info("Received request to create event: {}", request.getClass().getSimpleName());
        
        return Mono.just(request)
                .map(eventMapper::toDomain)
                .flatMap(createEventUseCase::createEvent)
                .map(eventMapper::toDTO)
                .doOnSuccess(response -> log.info("Event created with ID: {}", response.getId()))
                .doOnError(error -> log.error("Error creating event: {}", error.getMessage()));
    }
}
