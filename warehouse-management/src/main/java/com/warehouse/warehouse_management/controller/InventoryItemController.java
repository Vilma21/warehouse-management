package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.dto.item.InventoryItemRequest;
import com.warehouse.warehouse_management.dto.item.InventoryItemResponse;
import com.warehouse.warehouse_management.dto.response.MessageResponse;
import com.warehouse.warehouse_management.service.InventoryItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manager/inventory-items")
@Tag(
        name = "Inventory Items",
        description = "Endpoints for warehouse managers to view, create, update, and delete inventory items."
)
public class InventoryItemController {

    private final InventoryItemService inventoryItemService;

    public InventoryItemController(InventoryItemService inventoryItemService) {
        this.inventoryItemService = inventoryItemService;
    }

    @Operation(
            summary = "Get all inventory items",
            description = "Returns all inventory items with their basic information."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventory items retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping
    public ResponseEntity<List<InventoryItemResponse>> getAllItems() {
        return ResponseEntity.ok(inventoryItemService.getAllItems());
    }

    @Operation(
            summary = "Get inventory item by id",
            description = "Returns detailed information about a specific inventory item."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventory item retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Inventory item not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<InventoryItemResponse> getItemById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(inventoryItemService.getItemById(id));
    }

    @Operation(
            summary = "Create inventory item",
            description = "Creates a new inventory item."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventory item created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid inventory item data"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping
    public ResponseEntity<InventoryItemResponse> createItem(
            @Valid @RequestBody InventoryItemRequest request
    ) {
        return ResponseEntity.ok(inventoryItemService.createItem(request));
    }

    @Operation(
            summary = "Update inventory item",
            description = "Updates an existing inventory item by id."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventory item updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid inventory item data"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Inventory item not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<InventoryItemResponse> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody InventoryItemRequest request
    ) {
        return ResponseEntity.ok(inventoryItemService.updateItem(id, request));
    }

    @Operation(
            summary = "Delete inventory item",
            description = "Deletes an inventory item by id."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventory item deleted successfully"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Inventory item not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteItem(
            @PathVariable Long id
    ) {
        inventoryItemService.deleteItem(id);
        return ResponseEntity.ok(new MessageResponse("Item deleted successfully"));
    }
}
