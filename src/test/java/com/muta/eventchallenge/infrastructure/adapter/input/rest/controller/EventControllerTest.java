package com.muta.eventchallenge.infrastructure.adapter.input.rest.controller;

import com.muta.eventchallenge.application.exception.InvalidLicenseException;
import com.muta.eventchallenge.domain.model.*;
import com.muta.eventchallenge.domain.port.input.CreateEventUseCase;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.dto.CollectionEventRequestDTO;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.mapper.EventMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(EventController.class)
@Import(EventMapper.class)
class EventControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private CreateEventUseCase createEventUseCase;

    @Test
    void createEvent_WithValidCollectionEvent_ShouldReturn201() {
        CollectionEvent savedEvent = CollectionEvent.builder()
                .id(1L)
                .license(License.builder().id(1L).build())
                .warehouse(Warehouse.builder().id(1L).build())
                .material(Material.builder().id(1L).build())
                .supplier(Supplier.builder().id(1L).build())
                .collectedQuantity(BigDecimal.valueOf(100))
                .createdBy("test-user")
                .eventTimestamp(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        when(createEventUseCase.createEvent(any())).thenReturn(Mono.just(savedEvent));

        CollectionEventRequestDTO request = new CollectionEventRequestDTO();
        request.setLicenseId(1L);
        request.setWarehouseId(1L);
        request.setMaterialId(1L);
        request.setSupplierId(1L);
        request.setCollectedQuantity(BigDecimal.valueOf(100));
        request.setCreatedBy("test-user");

        webTestClient.post()
                .uri("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.eventType").isEqualTo("COLLECTION");
    }

    @Test
    void createEvent_WithInvalidLicense_ShouldReturn422() {
        when(createEventUseCase.createEvent(any()))
                .thenReturn(Mono.error(new InvalidLicenseException("License is not active")));

        CollectionEventRequestDTO request = new CollectionEventRequestDTO();
        request.setLicenseId(999L);
        request.setWarehouseId(1L);
        request.setMaterialId(1L);
        request.setSupplierId(1L);
        request.setCollectedQuantity(BigDecimal.valueOf(100));
        request.setCreatedBy("test-user");

        webTestClient.post()
                .uri("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.message").exists();
    }

    @Test
    void createEvent_WithMissingRequiredFields_ShouldReturn400() {
        CollectionEventRequestDTO request = new CollectionEventRequestDTO();

        webTestClient.post()
                .uri("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }
}
