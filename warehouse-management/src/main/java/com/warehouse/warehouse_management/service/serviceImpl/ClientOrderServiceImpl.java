package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.dto.order.OrderItemQuantityRequest;
import com.warehouse.warehouse_management.dto.order.OrderItemRequest;
import com.warehouse.warehouse_management.dto.order.OrderRequest;
import com.warehouse.warehouse_management.dto.order.OrderResponse;
import com.warehouse.warehouse_management.entity.InventoryItem;
import com.warehouse.warehouse_management.entity.order.Order;
import com.warehouse.warehouse_management.entity.order.OrderItem;
import com.warehouse.warehouse_management.entity.user.User;
import com.warehouse.warehouse_management.enums.OrderStatus;
import com.warehouse.warehouse_management.exception.BadRequestException;
import com.warehouse.warehouse_management.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management.mapper.OrderMapper;
import com.warehouse.warehouse_management.repository.InventoryItemRepository;
import com.warehouse.warehouse_management.repository.OrderRepository;
import com.warehouse.warehouse_management.repository.UserRepository;
import com.warehouse.warehouse_management.service.ClientOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class ClientOrderServiceImpl implements ClientOrderService {

    private final OrderRepository orderRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    @Override
    public OrderResponse createOrder(Long clientId, OrderRequest request) {
        log.info("Creating order for clientId={} with itemCount={}", clientId, request.getItems().size());
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Order order = new Order();
        order.setClient(client);
        order.setStatus(OrderStatus.CREATED);
        order.setOrderNumber(generateOrderNumber());

        addItemsToOrder(order, request.getItems());

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully for clientId={} orderId={} orderNumber={}",
                clientId, savedOrder.getId(), savedOrder.getOrderNumber());
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse addOrderItem(Long clientId, Long orderId, OrderItemRequest request) {
        log.info("Adding inventoryItemId={} to orderId={} for clientId={}",
                request.getInventoryItemId(), orderId, clientId);
        Order order = getClientOrder(clientId, orderId);
        checkOrderEditable(order);

        Optional<OrderItem> existingItemOpt = order.getItems().stream()
                .filter(item -> item.getInventoryItem().getId().equals(request.getInventoryItemId()))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            OrderItem existingItem = existingItemOpt.get();
            int newQuantity = existingItem.getRequestedQuantity() + request.getRequestedQuantity();
            existingItem.setRequestedQuantity(newQuantity);

            log.info("Updated quantity for inventoryItemId={} in orderId={} for clientId={}. New quantity={}",
                    request.getInventoryItemId(), orderId, clientId, newQuantity);
        } else {
            InventoryItem inventoryItem = getInventoryItem(request.getInventoryItemId());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setInventoryItem(inventoryItem);
            orderItem.setRequestedQuantity(request.getRequestedQuantity());

            order.getItems().add(orderItem);

            log.info("Added new inventoryItemId={} to orderId={} for clientId={}",
                    request.getInventoryItemId(), orderId, clientId);
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Inventory item added successfully to orderId={} for clientId={}", orderId, clientId);
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse updateOrderItemQuantity(Long clientId, Long orderId, Long orderItemId,
                                                 OrderItemQuantityRequest request) {
        log.info("Updating quantity for orderItemId={} in orderId={} for clientId={} to quantity={}",
                orderItemId, orderId, clientId, request.getRequestedQuantity());
        Order order = getClientOrder(clientId, orderId);
        checkOrderEditable(order);
        OrderItem orderItem = order.getItems().stream()
                .filter(item -> item.getId().equals(orderItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + orderItemId));

        orderItem.setRequestedQuantity(request.getRequestedQuantity());

        Order savedOrder = orderRepository.save(order);
        log.info("Order item quantity updated successfully for orderItemId={} in orderId={} for clientId={}",
                orderItemId, orderId, clientId);
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public void removeOrderItem(Long clientId, Long orderId, Long orderItemId) {
        log.info("Removing orderItemId={} from orderId={} for clientId={}", orderItemId, orderId, clientId);
        Order order = getClientOrder(clientId, orderId);
        checkOrderEditable(order);

        OrderItem orderItem = order.getItems().stream()
                .filter(item -> item.getId().equals(orderItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + orderItemId));

        order.removeItem(orderItem);

        if (order.getItems().isEmpty()) {
            log.warn("Attempt to remove last item from orderId={} for clientId={}", orderId, clientId);
            throw new BadRequestException("Order must contain at least one item");
        }

        log.info("Order item removed successfully from orderId={} for clientId={}", orderId, clientId);
        orderRepository.save(order);
    }

    @Override
    public OrderResponse cancelOrder(Long clientId, Long orderId) {
        log.info("Cancelling orderId={} for clientId={}", orderId, clientId);
        Order order = getClientOrder(clientId, orderId);
        if (!order.isCancelable()) {
            log.warn("Attempt to cancel non-cancelable orderId={} for clientId={} status={}",
                    orderId, clientId, order.getStatus());
            throw new BadRequestException("Order cannot be canceled when status is " + order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELED);

        Order savedOrder = orderRepository.save(order);
        log.info("Order cancelled successfully orderId={} for clientId={}", orderId, clientId);
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse submitOrder(Long clientId, Long orderId) {
        log.info("Submitting orderId={} for clientId={}", orderId, clientId);
        Order order = getClientOrder(clientId, orderId);

        if (!order.isSubmittable()) {
            log.warn("Attempt to submit invalid orderId={} for clientId={} status={}",
                    orderId, clientId, order.getStatus());
            throw new BadRequestException("Only CREATED or DECLINED orders can be submitted");
        }

        if (order.getItems() == null || order.getItems().isEmpty()) {
            log.warn("Attempt to submit empty orderId={} for clientId={}", orderId, clientId);
            throw new BadRequestException("Order must contain at least one item");
        }

        order.setStatus(OrderStatus.AWAITING_APPROVAL);
        order.setSubmittedDate(LocalDateTime.now());
        order.setDeclineReason(null);

        Order savedOrder = orderRepository.save(order);

        log.info("Order submitted successfully orderId={} for clientId={} status={}",
                orderId, clientId, savedOrder.getStatus());
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getClientOrders(Long clientId, OrderStatus status) {
        log.debug("Fetching orders for clientId={} status={}", clientId, status);
        List<Order> orders = (status == null)
                ? orderRepository.findByClientId(clientId)
                : orderRepository.findByClientIdAndStatus(clientId, status);

        List<OrderResponse> responses = new ArrayList<>();
        for (Order order : orders) {
            responses.add(orderMapper.toResponse(order));
        }

        log.debug("Fetched {} orders for clientId={} status={}", responses.size(), clientId, status);
        return responses;
    }

    private Order getClientOrder(Long clientId, Long orderId) {
        return orderRepository.findByIdAndClientId(orderId, clientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + orderId + " for client id: " + clientId
                ));
    }

    private InventoryItem getInventoryItem(Long inventoryItemId) {
        return inventoryItemRepository.findById(inventoryItemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory item not found with id: " + inventoryItemId
                ));
    }

    private String generateOrderNumber() {
        String orderNumber;
        do {
            orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (orderRepository.existsByOrderNumber(orderNumber));
        return orderNumber;
    }

    private void addItemsToOrder(Order order, List<OrderItemRequest> itemRequests) {
        for (OrderItemRequest itemRequest : itemRequests) {
            InventoryItem inventoryItem = getInventoryItem(itemRequest.getInventoryItemId());

            OrderItem orderItem = new OrderItem();
            orderItem.setInventoryItem(inventoryItem);
            orderItem.setRequestedQuantity(itemRequest.getRequestedQuantity());

            order.addItem(orderItem);
        }
    }

    private void checkOrderEditable(Order order) {
        if (!order.isEditable()) {
            throw new BadRequestException("Order can only be modified when status is CREATED or DECLINED");
        }
    }

}


