package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.dto.delivery.ScheduleDeliveryRequest;
import com.warehouse.warehouse_management.dto.response.ApiErrorResponse;
import com.warehouse.warehouse_management.dto.response.MessageResponse;
import com.warehouse.warehouse_management.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/manager/deliveries")
@RequiredArgsConstructor
@Tag(name = "Delivery Management", description = "Operations for scheduling and fulfilling deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Operation(
            summary = "Schedule a delivery",
            description = "Schedules a delivery for selected orders, trucks, and delivery date"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Delivery scheduled successfully",
                    content = @Content(schema = @Schema(implementation = Long.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request, insufficient stock, invalid orders, or insufficient truck capacity",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Long> scheduleDelivery(@Valid @RequestBody ScheduleDeliveryRequest request) {
        Long deliveryId = deliveryService.scheduleDelivery(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(deliveryId);
    }

    @Operation(
            summary = "Get available delivery dates",
            description = "Returns all available delivery dates for the provided order IDs based on required volume and truck availability"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Available dates retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = LocalDate.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid order selection or unschedulable orders",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/orders/{orderId}/available-dates")
    public ResponseEntity<Set<LocalDate>> getAvailableDates(@PathVariable Long orderId) {
        return ResponseEntity.ok(deliveryService.getAvailableDates(orderId));
    }

    @Operation(
            summary = "Fulfill due deliveries",
            description = "Marks all deliveries due today as fulfilled by updating their orders' status"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Due deliveries fulfilled successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/fulfill-due")
    public ResponseEntity<MessageResponse> fulfillDueDeliveries() {
        deliveryService.fulfillDueDeliveries();
        return ResponseEntity.ok(new MessageResponse("Due deliveries fulfilled successfully"));
    }
}
