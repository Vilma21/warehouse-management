package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.dto.order.OrderDecisionRequest;
import com.warehouse.warehouse_management.dto.order.OrderResponse;
import com.warehouse.warehouse_management.dto.order.OrderDetailResponse;
import com.warehouse.warehouse_management.enums.OrderStatus;
import com.warehouse.warehouse_management.service.WarehouseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manager/orders")
@Tag(
        name = "Warehouse Orders",
        description = "Endpoints for warehouse managers to view, approve, and decline client orders."
)
@AllArgsConstructor
public class WarehouseOrderController {

    private final WarehouseOrderService warehouseOrderService;

    @Operation(
            summary = "Get all orders",
            description = "Returns all orders with basic information only. Can be filtered by status. Orders are sorted by submission date descending."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(
            @RequestParam(required = false) OrderStatus status
    ) {
        return ResponseEntity.ok(warehouseOrderService.getOrders(status));
    }

    @Operation(
            summary = "Get order details",
            description = "Returns detailed information about a specific order."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order details retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailResponse> getOrderDetails(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(warehouseOrderService.getOrderDetails(orderId));
    }

    @Operation(
            summary = "Approve an order",
            description = "Approves an order that is awaiting approval."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order approved successfully"),
            @ApiResponse(responseCode = "400", description = "Order cannot be approved in its current state"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PostMapping("/{orderId}/approve")
    public ResponseEntity<OrderResponse> approveOrder(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(warehouseOrderService.approveOrder(orderId));
    }

    @Operation(
            summary = "Decline an order",
            description = "Declines an order that is awaiting approval and stores the decline reason."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order declined successfully"),
            @ApiResponse(responseCode = "400", description = "Order cannot be declined in its current state or decline reason is invalid"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PostMapping("/{orderId}/decline")
    public ResponseEntity<OrderResponse> declineOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderDecisionRequest request
    ) {
        return ResponseEntity.ok(
                warehouseOrderService.declineOrder(orderId, request.getReason())
        );
    }
}
