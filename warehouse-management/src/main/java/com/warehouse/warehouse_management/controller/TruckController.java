package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.dto.response.ApiErrorResponse;
import com.warehouse.warehouse_management.dto.response.MessageResponse;
import com.warehouse.warehouse_management.dto.truck.TruckRequest;
import com.warehouse.warehouse_management.dto.truck.TruckResponse;
import com.warehouse.warehouse_management.service.TruckService;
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

import java.util.List;

@RestController
@RequestMapping("/api/manager/trucks")
@RequiredArgsConstructor
@Tag(name = "Truck Management", description = "Administrative operations for managing trucks")
public class TruckController {

    private final TruckService truckService;

    @Operation(
            summary = "Create a new truck",
            description = "Creates a new truck with chassis number, license plate, and container volume"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Truck created successfully",
                    content = @Content(schema = @Schema(implementation = TruckResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<TruckResponse> createTruck(@Valid @RequestBody TruckRequest request) {
        TruckResponse response = truckService.createTruck(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Get all trucks",
            description = "Returns a list of all registered trucks"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trucks retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TruckResponse.class)))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<TruckResponse>> getAllTrucks() {
        return ResponseEntity.ok(truckService.getAllTrucks());
    }

    @Operation(
            summary = "Get truck by ID",
            description = "Returns a single truck by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Truck retrieved successfully",
                    content = @Content(schema = @Schema(implementation = TruckResponse.class))),
            @ApiResponse(responseCode = "404", description = "Truck not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<TruckResponse> getTruckById(@PathVariable Long id) {
        return ResponseEntity.ok(truckService.getTruckById(id));
    }

    @Operation(
            summary = "Update truck",
            description = "Updates chassis number, license plate, or container volume of an existing truck"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Truck updated successfully",
                    content = @Content(schema = @Schema(implementation = TruckResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Truck not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<TruckResponse> updateTruck(@PathVariable Long id,
                                                     @Valid @RequestBody TruckRequest request) {
        return ResponseEntity.ok(truckService.updateTruck(id, request));
    }

    @Operation(
            summary = "Delete truck",
            description = "Deletes a truck by ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Truck deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Truck not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteTruck(@PathVariable Long id) {
        truckService.deleteTruck(id);
        return ResponseEntity.ok(new MessageResponse("Truck deleted successfully"));

    }
}
