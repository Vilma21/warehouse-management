package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.dto.delivery.DeliverySummaryResponse;
import com.warehouse.warehouse_management.dto.order.OrderResponse;
import com.warehouse.warehouse_management.dto.order.OrderDetailResponse;
import com.warehouse.warehouse_management.entity.order.Order;
import com.warehouse.warehouse_management.enums.OrderStatus;
import com.warehouse.warehouse_management.exception.BadRequestException;
import com.warehouse.warehouse_management.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management.mapper.OrderMapper;
import com.warehouse.warehouse_management.repository.DeliveryOrderRepository;
import com.warehouse.warehouse_management.repository.OrderRepository;
import com.warehouse.warehouse_management.service.WarehouseOrderService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Log4j2
@Service
@AllArgsConstructor
@Transactional
public class WarehouseOrderServiceImpl implements WarehouseOrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final DeliveryOrderRepository deliveryOrderRepository;

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(OrderStatus status) {
        log.debug("Fetching warehouse orders. status={}", status);

        List<Order> orders = status != null
                ? orderRepository.findByStatusOrderBySubmittedDateDesc(status)
                : orderRepository.findAllByOrderBySubmittedDateDesc();

        List<OrderResponse> responses = orders.stream()
                .map(orderMapper::toResponse)
                .toList();

        log.debug("Fetched {} warehouse orders. status={}", responses.size(), status);
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetails(Long orderId) {
        log.debug("Fetching warehouse order details. orderId={}", orderId);

        Order order = getOrderOrThrow(orderId);
        DeliverySummaryResponse delivery = deliveryOrderRepository.findDetailedByOrderId(orderId);
        OrderDetailResponse response = orderMapper.toDetailResponse(order, delivery);

        log.debug("Warehouse order details fetched successfully. orderId={}, status={}",
                orderId, order.getStatus());

        return response;
    }

    @Override
    public OrderResponse approveOrder(Long orderId) {
        log.info("Approving warehouse order. orderId={}", orderId);
        Order order = getOrderOrThrow(orderId);

        if (!order.canBeApproved()) {
            log.warn("Order approval failed: invalid status transition. orderId={}, currentStatus={}",
                    orderId, order.getStatus());
            throw new BadRequestException("Only orders awaiting approval can be approved");
        }

        order.setStatus(OrderStatus.APPROVED);
        order.setDeclineReason(null);
        orderRepository.save(order);

        log.info("Warehouse order approved successfully. orderId={}, newStatus={}",
                orderId, order.getStatus());

        return orderMapper.toResponse(order);
    }

    @Override
    public OrderResponse declineOrder(Long orderId, String reason) {
        log.info("Declining warehouse order. orderId={}", orderId);
        Order order = getOrderOrThrow(orderId);

        if (!order.canBeDeclined()) {
            log.warn("Order decline failed: invalid status transition. orderId={}, currentStatus={}",
                    orderId, order.getStatus());
            throw new BadRequestException("Only orders awaiting approval can be declined");
        }

        if (reason == null || reason.isBlank()) {
            log.warn("Order decline failed: missing decline reason. orderId={}", orderId);
            throw new BadRequestException("Decline reason is required");
        }

        order.setStatus(OrderStatus.DECLINED);
        order.setDeclineReason(reason.trim());
        orderRepository.save(order);

        log.info("Warehouse order declined successfully. orderId={}, newStatus={}",
                orderId, order.getStatus());

        return orderMapper.toResponse(order);
    }

    private Order getOrderOrThrow(Long orderId) {
        return orderRepository.findDetailedById(orderId)
                .orElseThrow(() -> {
                    log.warn("Warehouse order not found. orderId={}", orderId);
                    return new ResourceNotFoundException("Order not found with id: " + orderId);
                });
    }
}
