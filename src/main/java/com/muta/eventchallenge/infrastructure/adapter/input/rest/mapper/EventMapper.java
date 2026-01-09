package com.muta.eventchallenge.infrastructure.adapter.input.rest.mapper;

import com.muta.eventchallenge.domain.model.*;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.dto.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EventMapper {

    public OperationalEvent toDomain(EventRequestDTO dto) {
        if (dto instanceof CollectionEventRequestDTO collectionDto) {
            return CollectionEvent.builder()
                    .license(License.builder().id(collectionDto.getLicenseId()).build())
                    .warehouse(Warehouse.builder().id(collectionDto.getWarehouseId()).build())
                    .material(Material.builder().id(collectionDto.getMaterialId()).build())
                    .eventTimestamp(collectionDto.getEventTimestamp())
                    .createdBy(collectionDto.getCreatedBy())
                    .supplier(Supplier.builder().id(collectionDto.getSupplierId()).build())
                    .collectedQuantity(collectionDto.getCollectedQuantity())
                    .build();
        } else if (dto instanceof TransferEventRequestDTO transferDto) {
            return TransferEvent.builder()
                    .license(License.builder().id(transferDto.getLicenseId()).build())
                    .warehouse(Warehouse.builder().id(transferDto.getWarehouseId()).build())
                    .material(Material.builder().id(transferDto.getMaterialId()).build())
                    .eventTimestamp(transferDto.getEventTimestamp())
                    .createdBy(transferDto.getCreatedBy())
                    .sourceWarehouse(Warehouse.builder().id(transferDto.getSourceWarehouseId()).build())
                    .targetWarehouse(Warehouse.builder().id(transferDto.getTargetWarehouseId()).build())
                    .transferredQuantity(transferDto.getTransferredQuantity())
                    .build();
        } else if (dto instanceof SaleEventRequestDTO saleDto) {
            return SaleEvent.builder()
                    .license(License.builder().id(saleDto.getLicenseId()).build())
                    .warehouse(Warehouse.builder().id(saleDto.getWarehouseId()).build())
                    .material(Material.builder().id(saleDto.getMaterialId()).build())
                    .eventTimestamp(saleDto.getEventTimestamp())
                    .createdBy(saleDto.getCreatedBy())
                    .customer(Customer.builder().id(saleDto.getCustomerId()).build())
                    .soldQuantity(saleDto.getSoldQuantity())
                    .unitPrice(saleDto.getUnitPrice())
                    .build();
        } else if (dto instanceof AdjustmentEventRequestDTO adjustmentDto) {
            return AdjustmentEvent.builder()
                    .license(License.builder().id(adjustmentDto.getLicenseId()).build())
                    .warehouse(Warehouse.builder().id(adjustmentDto.getWarehouseId()).build())
                    .material(Material.builder().id(adjustmentDto.getMaterialId()).build())
                    .eventTimestamp(adjustmentDto.getEventTimestamp())
                    .createdBy(adjustmentDto.getCreatedBy())
                    .reason(adjustmentDto.getReason())
                    .adjustedQuantity(adjustmentDto.getAdjustedQuantity())
                    .adjustmentType(adjustmentDto.getAdjustmentType())
                    .build();
        }
        throw new IllegalArgumentException("Unknown event type: " + dto.getClass().getSimpleName());
    }

    public EventResponseDTO toDTO(OperationalEvent event) {
        EventResponseDTO.EventResponseDTOBuilder builder = EventResponseDTO.builder()
                .id(event.getId())
                .eventType(event.getEventType())
                .licenseId(event.getLicense().getId())
                .warehouseId(event.getWarehouse().getId())
                .materialId(event.getMaterial().getId())
                .eventTimestamp(event.getEventTimestamp())
                .createdBy(event.getCreatedBy())
                .createdAt(event.getCreatedAt());

        Map<String, Object> details = new HashMap<>();
        if (event instanceof CollectionEvent collectionEvent) {
            details.put("supplierId", collectionEvent.getSupplier().getId());
            details.put("collectedQuantity", collectionEvent.getCollectedQuantity());
        } else if (event instanceof TransferEvent transferEvent) {
            details.put("sourceWarehouseId", transferEvent.getSourceWarehouse().getId());
            details.put("targetWarehouseId", transferEvent.getTargetWarehouse().getId());
            details.put("transferredQuantity", transferEvent.getTransferredQuantity());
        } else if (event instanceof SaleEvent saleEvent) {
            details.put("customerId", saleEvent.getCustomer().getId());
            details.put("soldQuantity", saleEvent.getSoldQuantity());
            details.put("unitPrice", saleEvent.getUnitPrice());
        } else if (event instanceof AdjustmentEvent adjustmentEvent) {
            details.put("reason", adjustmentEvent.getReason());
            details.put("adjustedQuantity", adjustmentEvent.getAdjustedQuantity());
            details.put("adjustmentType", adjustmentEvent.getAdjustmentType());
        }

        return builder.details(details).build();
    }

    public InventoryResponseDTO toDTO(InventorySnapshot snapshot) {
        return InventoryResponseDTO.builder()
                .licenseId(snapshot.getLicenseId())
                .warehouseId(snapshot.getWarehouseId())
                .materialId(snapshot.getMaterialId())
                .currentQuantity(snapshot.getCurrentQuantity())
                .licenseName(snapshot.getLicenseName())
                .warehouseName(snapshot.getWarehouseName())
                .materialName(snapshot.getMaterialName())
                .build();
    }
}
