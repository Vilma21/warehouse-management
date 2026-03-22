package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.dto.order.OrderItemQuantityRequest;
import com.warehouse.warehouse_management.dto.order.OrderItemRequest;
import com.warehouse.warehouse_management.dto.order.OrderRequest;
import com.warehouse.warehouse_management.dto.order.OrderResponse;
import com.warehouse.warehouse_management.enums.OrderStatus;

import java.util.List;

public interface ClientOrderService {

    OrderResponse createOrder(Long clientId, OrderRequest request);

    OrderResponse addOrderItem(Long clientId, Long orderId, OrderItemRequest request);

    OrderResponse updateOrderItemQuantity(Long clientId, Long orderId, Long orderItemId,
                                          OrderItemQuantityRequest request);

    void removeOrderItem(Long clientId, Long orderId, Long orderItemId);

    OrderResponse submitOrder(Long clientId, Long orderId);

    OrderResponse cancelOrder(Long clientId, Long orderId);

    List<OrderResponse> getClientOrders(Long clientId, OrderStatus status);

}
