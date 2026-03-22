package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.dto.order.OrderResponse;
import com.warehouse.warehouse_management.dto.order.OrderDetailResponse;
import com.warehouse.warehouse_management.enums.OrderStatus;

import java.util.List;

public interface WarehouseOrderService {

    List<OrderResponse> getOrders(OrderStatus status);

    OrderDetailResponse getOrderDetails(Long orderId);

    OrderResponse approveOrder(Long orderId);

    OrderResponse declineOrder(Long orderId, String reason);
}
