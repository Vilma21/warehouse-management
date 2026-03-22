package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.dto.order.OrderItemQuantityRequest;
import com.warehouse.warehouse_management.dto.order.OrderItemRequest;
import com.warehouse.warehouse_management.dto.order.OrderRequest;
import com.warehouse.warehouse_management.dto.order.OrderResponse;
import com.warehouse.warehouse_management.dto.response.MessageResponse;
import com.warehouse.warehouse_management.enums.OrderStatus;
import com.warehouse.warehouse_management.security.CustomUserPrincipal;
import com.warehouse.warehouse_management.service.ClientOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client/orders")
@RequiredArgsConstructor
@Tag(
        name = "Client Orders",
        description = "Endpoints for authenticated clients to create, manage, submit, cancel, and view their orders."
)
public class ClientOrderController {

    private final ClientOrderService clientOrderService;

    @Operation(
            summary = "Create a new order",
            description = "Creates a new order for the authenticated client using the provided order data."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order request"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal CustomUserPrincipal userDetails,
            @Valid @RequestBody OrderRequest request
    ) {
        OrderResponse response = clientOrderService.createOrder(userDetails.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Add an item to an order",
            description = "Adds a new item to the specified order belonging to the authenticated client."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order item added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order item request"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PostMapping("/{orderId}/items")
    public ResponseEntity<OrderResponse> addOrderItem(
            @AuthenticationPrincipal CustomUserPrincipal userDetails,
            @PathVariable Long orderId,
            @Valid @RequestBody OrderItemRequest request
    ) {
        OrderResponse response = clientOrderService.addOrderItem(userDetails.getId(), orderId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Update order item quantity",
            description = "Updates the quantity of a specific item in the specified order for the authenticated client."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order item quantity updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity request"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Order or order item not found")
    })
    @PutMapping("/{orderId}/items/{orderItemId}/quantity")
    public ResponseEntity<OrderResponse> updateOrderItemQuantity(
            @AuthenticationPrincipal CustomUserPrincipal userDetails,
            @PathVariable Long orderId,
            @PathVariable Long orderItemId,
            @Valid @RequestBody OrderItemQuantityRequest request
    ) {
        OrderResponse response = clientOrderService.updateOrderItemQuantity(
                userDetails.getId(), orderId, orderItemId, request
        );
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Remove an item from an order",
            description = "Removes a specific item from the specified order belonging to the authenticated client."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Order item removed successfully"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Order or order item not found")
    })
    @DeleteMapping("/{orderId}/items/{orderItemId}")
    public ResponseEntity<MessageResponse> removeOrderItem(
            @AuthenticationPrincipal CustomUserPrincipal userDetails,
            @PathVariable Long orderId,
            @PathVariable Long orderItemId
    ) {
        clientOrderService.removeOrderItem(userDetails.getId(), orderId, orderItemId);
        return ResponseEntity.ok(new MessageResponse("Item removed successfully"));
    }

    @Operation(
            summary = "Submit an order",
            description = "Submits the specified order for processing for the authenticated client."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order submitted successfully"),
            @ApiResponse(responseCode = "400", description = "Order cannot be submitted in its current state"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PostMapping("/{orderId}/submit")
    public ResponseEntity<OrderResponse> submitOrder(
            @AuthenticationPrincipal CustomUserPrincipal userDetails,
            @PathVariable Long orderId
    ) {
        OrderResponse response = clientOrderService.submitOrder(userDetails.getId(), orderId);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Cancel an order",
            description = "Cancels the specified order for the authenticated client if cancellation is allowed."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order cancelled successfully"),
            @ApiResponse(responseCode = "400", description = "Order cannot be cancelled in its current state"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @AuthenticationPrincipal CustomUserPrincipal userDetails,
            @PathVariable Long orderId
    ) {
        OrderResponse response = clientOrderService.cancelOrder(userDetails.getId(), orderId);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get client orders",
            description = "Returns all orders for the authenticated client. Results can optionally be filtered by order status."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getClientOrders(
            @AuthenticationPrincipal CustomUserPrincipal userDetails,
            @RequestParam(required = false) OrderStatus status
    ) {
        List<OrderResponse> responses = clientOrderService.getClientOrders(userDetails.getId(), status);
        return ResponseEntity.ok(responses);
    }
}
