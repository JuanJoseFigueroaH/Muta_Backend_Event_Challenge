package com.muta.eventchallenge.infrastructure.adapter.input.rest.exception;

import com.fasterxml.jackson.databind.exc.InvalidTypeIdException;
import com.muta.eventchallenge.application.exception.InvalidLicenseException;
import com.muta.eventchallenge.application.exception.ValidationException;
import com.muta.eventchallenge.infrastructure.adapter.input.rest.dto.ErrorResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(
            WebExchangeBindException ex, ServerWebExchange exchange) {
        
        List<String> errors = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> {
                    if (error instanceof FieldError fieldError) {
                        return fieldError.getField() + ": " + fieldError.getDefaultMessage();
                    }
                    return error.getDefaultMessage();
                })
                .collect(Collectors.toList());

        ErrorResponseDTO errorResponse = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .message("Validation failed")
                .path(exchange.getRequest().getPath().value())
                .errors(errors)
                .build();

        log.error("Validation error: {}", errors);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponseDTO> handleBusinessValidationException(
            ValidationException ex, ServerWebExchange exchange) {
        
        ErrorResponseDTO errorResponse = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .path(exchange.getRequest().getPath().value())
                .errors(List.of(ex.getMessage()))
                .build();

        log.error("Business validation error: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(InvalidLicenseException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidLicenseException(
            InvalidLicenseException ex, ServerWebExchange exchange) {
        
        ErrorResponseDTO errorResponse = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNPROCESSABLE_ENTITY.value())
                .message(ex.getMessage())
                .path(exchange.getRequest().getPath().value())
                .errors(List.of(ex.getMessage()))
                .build();

        log.error("Invalid license error: {}", ex.getMessage());
        return ResponseEntity.unprocessableEntity().body(errorResponse);
    }

    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponseDTO> handleServerWebInputException(
            ServerWebInputException ex, ServerWebExchange exchange) {
        
        List<String> errors = new ArrayList<>();
        String message = "Invalid request format";
        
        if (ex.getCause() instanceof DecodingException decodingEx) {
            if (decodingEx.getCause() instanceof InvalidTypeIdException typeEx) {
                String typeId = extractTypeId(typeEx.getMessage());
                message = "Invalid event type: '" + typeId + "'";
                errors.add("Valid event types are: COLLECTION, TRANSFER, SALE, ADJUSTMENT");
                errors.add("Please ensure the 'eventType' field contains one of these values");
                errors.add("Each event type requires specific fields:");
                errors.add("  - COLLECTION: collectedQuantity, supplierId");
                errors.add("  - TRANSFER: transferredQuantity, sourceWarehouseId, targetWarehouseId");
                errors.add("  - SALE: soldQuantity, unitPrice, customerId");
                errors.add("  - ADJUSTMENT: adjustedQuantity, adjustmentType (IN/OUT)");
            } else {
                message = "JSON parsing error";
                errors.add(decodingEx.getMessage());
            }
        } else {
            errors.add(ex.getReason() != null ? ex.getReason() : ex.getMessage());
        }

        ErrorResponseDTO errorResponse = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .message(message)
                .path(exchange.getRequest().getPath().value())
                .errors(errors)
                .build();

        log.error("Request parsing error: {}", message);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponseDTO> handleRuntimeException(
            RuntimeException ex, ServerWebExchange exchange) {
        
        ErrorResponseDTO errorResponse = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.SERVICE_UNAVAILABLE.value())
                .message("Service temporarily unavailable")
                .path(exchange.getRequest().getPath().value())
                .errors(List.of(ex.getMessage()))
                .build();

        log.error("Runtime error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
    }

    private String extractTypeId(String message) {
        if (message != null && message.contains("type id '")) {
            int start = message.indexOf("type id '") + 9;
            int end = message.indexOf("'", start);
            if (end > start) {
                return message.substring(start, end);
            }
        }
        return "unknown";
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(
            Exception ex, ServerWebExchange exchange) {
        
        ErrorResponseDTO errorResponse = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("An unexpected error occurred")
                .path(exchange.getRequest().getPath().value())
                .errors(List.of(ex.getMessage()))
                .build();

        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(errorResponse);
    }
}
