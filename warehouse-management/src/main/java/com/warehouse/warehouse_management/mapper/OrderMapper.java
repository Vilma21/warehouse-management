package com.warehouse.warehouse_management.mapper;

import com.warehouse.warehouse_management.dto.delivery.DeliverySummaryResponse;
import com.warehouse.warehouse_management.dto.order.OrderItemResponse;
import com.warehouse.warehouse_management.dto.order.OrderResponse;
import com.warehouse.warehouse_management.dto.order.OrderDetailResponse;
import com.warehouse.warehouse_management.entity.order.Order;
import com.warehouse.warehouse_management.entity.order.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(this::toItemResponse)
                .toList();

        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setStatus(order.getStatus());
        response.setDeadlineDate(order.getDeadlineDate());
        response.setDeclineReason(order.getDeclineReason());
        response.setSubmittedDate(order.getSubmittedDate());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setItems(itemResponses);

        return response;
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(item.getId());
        response.setInventoryItemId(item.getInventoryItem().getId());
        response.setItemName(item.getInventoryItem().getItemName());
        response.setRequestedQuantity(item.getRequestedQuantity());
        response.setUnitPrice(item.getInventoryItem().getUnitPrice());
        response.setPackageVolume(item.getInventoryItem().getPackageVolume());

        return response;
    }

    public OrderDetailResponse toDetailResponse(Order order, DeliverySummaryResponse deliveryResponse) {
        List<OrderItemResponse> itemResponses = order.getItems() == null
                ? List.of()
                : order.getItems()
                .stream()
                .map(this::toItemResponse)
                .toList();

        OrderDetailResponse response = new OrderDetailResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setStatus(order.getStatus());
        response.setSubmittedDate(order.getSubmittedDate());
        response.setDeadlineDate(order.getDeadlineDate());
        response.setDeclineReason(order.getDeclineReason());

        response.setClientId(order.getClient() != null ? order.getClient().getId() : null);
        response.setClientName(order.getClient().getUsername());
        response.setClientEmail(order.getClient() != null ? order.getClient().getEmail() : null);

        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setItems(itemResponses);
        response.setDelivery(deliveryResponse);
        return response;
    }

}
