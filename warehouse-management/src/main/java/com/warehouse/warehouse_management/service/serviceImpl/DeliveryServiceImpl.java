package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.dto.delivery.ScheduleDeliveryRequest;
import com.warehouse.warehouse_management.entity.delivery.Delivery;
import com.warehouse.warehouse_management.entity.delivery.DeliveryOrder;
import com.warehouse.warehouse_management.entity.option.SystemOption;
import com.warehouse.warehouse_management.entity.order.Order;
import com.warehouse.warehouse_management.enums.OrderStatus;
import com.warehouse.warehouse_management.exception.BusinessException;
import com.warehouse.warehouse_management.projection.OrderSchedulingProjection;
import com.warehouse.warehouse_management.projection.OrderVolumeProjection;
import com.warehouse.warehouse_management.projection.TruckCapacityProjection;
import com.warehouse.warehouse_management.repository.*;
import com.warehouse.warehouse_management.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class DeliveryServiceImpl implements DeliveryService {

    private static final int MAX_AVAILABLE_DAYS = 30;
    private static final String PERIOD_SCHEDULING_OPTION = "PERIOD_SCHEDULING_OPTION";

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final TruckRepository truckRepository;
    private final SystemOptionRepository systemOptionRepository;
    private final InventoryItemRepository inventoryItemRepository;

    @Override
    public Long scheduleDelivery(ScheduleDeliveryRequest request) {
        log.info("Scheduling delivery started. orderIds={}, truckIds={}, deliveryDate={}",
                request != null ? request.getOrderIds() : null,
                request != null ? request.getTruckIds() : null,
                request != null ? request.getDeliveryDate() : null);
        validateRequest(request);

        List<OrderSchedulingProjection> orderRows =
                orderRepository.findSchedulingRows(request.getOrderIds());
        validateOrders(request.getOrderIds(), orderRows);

        List<TruckCapacityProjection> truckRows =
                truckRepository.findSchedulingRows(request.getTruckIds());
        validateTrucks(request.getTruckIds(), request.getDeliveryDate(), truckRows);

        BigDecimal requiredVolume = calculateRequiredVolume(orderRows);
        BigDecimal selectedCapacity = calculateTruckCapacity(truckRows);

        log.debug("Delivery capacity check. requiredVolume={}, selectedCapacity={}, orderIds={}, truckIds={}",
                requiredVolume, selectedCapacity, request.getOrderIds(), request.getTruckIds());
        validateCapacity(requiredVolume, selectedCapacity);

        Map<Long, Integer> inventoryNeeds = validateAndCollectInventoryNeeds(orderRows);
        log.debug("Inventory needs collected for delivery. inventoryNeeds={}", inventoryNeeds);
        reserveInventory(inventoryNeeds);

        orderRepository.updateStatusByIds(request.getOrderIds(), OrderStatus.UNDER_DELIVERY);
        log.info("Orders marked as UNDER_DELIVERY. orderIds={}", request.getOrderIds());

        Delivery delivery = buildDelivery(request);

        try {
            Delivery saved = deliveryRepository.saveAndFlush(delivery);
            log.info("Delivery scheduled successfully. deliveryId={}, deliveryDate={}, orderIds={}, truckIds={}",
                    saved.getId(), request.getDeliveryDate(), request.getOrderIds(), request.getTruckIds());
            return saved.getId();
        } catch (DataIntegrityViolationException ex) {
            log.warn("Delivery scheduling failed due to truck assignment conflict. deliveryDate={}, truckIds={}",
                    request.getDeliveryDate(), request.getTruckIds(), ex);
            throw new BusinessException(
                    "One or more selected trucks are already assigned on the requested date."
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Set<LocalDate> getAvailableDates(Long orderId) {
        log.info("Fetching available delivery dates for orderId={}", orderId);
        BigDecimal requiredVolume = getRequiredVolumeForOrder(orderId);
        int schedulingDays = resolveSchedulingPeriod();
        LocalDate today = LocalDate.now();

        Set<LocalDate> availableDates = new HashSet<>();

        for (int i = 0; i < schedulingDays; i++) {
            LocalDate candidateDate = today.plusDays(i);

            if (isWeekend(candidateDate)) {
                continue;
            }

            BigDecimal availableCapacity =
                    truckRepository.findAvailableCapacityByDate(candidateDate);

            if (availableCapacity.compareTo(requiredVolume) >= 0) {
                availableDates.add(candidateDate);
            }
        }

        log.info("Available delivery dates resolved. orderId={}, requiredVolume={}, schedulingDays={}, availableDates={}",
                orderId, requiredVolume, schedulingDays, availableDates);
        return availableDates;
    }

    @Override
    public void fulfillDueDeliveries() {
        LocalDate today = LocalDate.now();
        log.info("Fulfilling due deliveries for date={}", today);
        List<Delivery> dueDeliveries = deliveryRepository.findDueDeliveries(today);
        int fulfilledOrders = 0;

        for (Delivery delivery : dueDeliveries) {
            for (DeliveryOrder deliveryOrder : delivery.getDeliveryOrders()) {
                Order order = deliveryOrder.getOrder();

                if (order.getStatus() != OrderStatus.FULFILLED) {
                    order.setStatus(OrderStatus.FULFILLED);
                    fulfilledOrders++;
                }
            }
        }
        log.info("Due deliveries processed. date={}, deliveriesCount={}, fulfilledOrders={}",
                today, dueDeliveries.size(), fulfilledOrders);
    }

    private Delivery buildDelivery(ScheduleDeliveryRequest request) {
        Delivery delivery = new Delivery();
        delivery.setDeliveryDate(request.getDeliveryDate());

        for (Long orderId : request.getOrderIds()) {
            delivery.addOrder(orderRepository.getReferenceById(orderId));
        }

        for (Long truckId : request.getTruckIds()) {
            delivery.addTruck(
                    truckRepository.getReferenceById(truckId),
                    request.getDeliveryDate()
            );
        }

        return delivery;
    }

    private void validateRequest(ScheduleDeliveryRequest request) {
        if (request == null) {
            throw new BusinessException("Schedule delivery request is required");
        }

        validateDeliveryDate(request.getDeliveryDate());
    }

    private void validateDeliveryDate(LocalDate deliveryDate) {
        if (isWeekend(deliveryDate)) {
            log.warn("Delivery validation failed: weekend delivery attempted. deliveryDate={}", deliveryDate);
            throw new BusinessException("Weekend deliveries are not allowed");
        }
    }

    private void validateOrders(Set<Long> requestedOrderIds,
                                List<OrderSchedulingProjection> orderRows) {

        Set<Long> foundOrderIds = new HashSet<>();
        List<String> invalidOrders = new ArrayList<>();

        for (OrderSchedulingProjection row : orderRows) {
            Long orderId = row.getOrderId();

            if (foundOrderIds.add(orderId) && row.getOrderStatus() != OrderStatus.APPROVED) {
                invalidOrders.add(row.getOrderNumber() + "[" + row.getOrderStatus() + "]");
            }
        }

        if (foundOrderIds.size() != requestedOrderIds.size()) {
            Set<Long> missingOrderIds = new HashSet<>(requestedOrderIds);
            missingOrderIds.removeAll(foundOrderIds);

            log.warn("Order validation failed: orders not found. requestedOrderIds={}, missingOrderIds={}",
                    requestedOrderIds, missingOrderIds);

            throw new BusinessException("Orders not found: " + missingOrderIds);
        }

        if (!invalidOrders.isEmpty()) {
            log.warn("Order validation failed: unschedulable orders. invalidOrders={}", invalidOrders);

            throw new BusinessException(
                    "Some orders are not schedulable: " + String.join(", ", invalidOrders)
            );
        }
    }

    private void validateTrucks(Set<Long> requestedTruckIds,
                                LocalDate deliveryDate,
                                List<TruckCapacityProjection> truckRows) {

        Set<Long> foundTruckIds = new HashSet<>();
        for (TruckCapacityProjection row : truckRows) {
            foundTruckIds.add(row.getTruckId());
        }

        if (foundTruckIds.size() != requestedTruckIds.size()) {
            Set<Long> missingTruckIds = new HashSet<>(requestedTruckIds);

            for (Long foundTruckId : foundTruckIds) {
                missingTruckIds.remove(foundTruckId);
            }

            throw new BusinessException("Trucks not found: " + missingTruckIds);
        }

        List<Long> unavailableTruckIds =
                truckRepository.findUnavailableTruckIds(deliveryDate, requestedTruckIds);

        if (!unavailableTruckIds.isEmpty()) {
            throw new BusinessException(
                    "Some selected trucks are already assigned on the requested date: "
                            + unavailableTruckIds
            );
        }
    }

    private BigDecimal calculateRequiredVolume(List<OrderSchedulingProjection> orderRows) {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderSchedulingProjection row : orderRows) {
            BigDecimal packageVolume =
                    row.getPackageVolume() == null ? BigDecimal.ZERO : row.getPackageVolume();

            BigDecimal requestedQuantity = BigDecimal.valueOf(row.getRequestedQuantity());
            total = total.add(packageVolume.multiply(requestedQuantity));
        }

        return total;
    }

    private BigDecimal calculateTruckCapacity(List<TruckCapacityProjection> truckRows) {
        BigDecimal totalCapacity = BigDecimal.ZERO;

        for (TruckCapacityProjection row : truckRows) {
            BigDecimal containerVolume =
                    row.getContainerVolume() == null ? BigDecimal.ZERO : row.getContainerVolume();

            totalCapacity = totalCapacity.add(containerVolume);
        }

        return totalCapacity;
    }

    private void validateCapacity(BigDecimal requiredVolume, BigDecimal selectedCapacity) {
        if (selectedCapacity.compareTo(requiredVolume) < 0) {
            throw new BusinessException(
                    "Selected trucks capacity is insufficient. Required: "
                            + requiredVolume + ", available: " + selectedCapacity
            );
        }
    }

    private Map<Long, Integer> validateAndCollectInventoryNeeds(
            List<OrderSchedulingProjection> orderRows
    ) {
        Map<Long, Integer> requestedByItem = new HashMap<>();
        Map<Long, Integer> availableByItem = new HashMap<>();

        for (OrderSchedulingProjection row : orderRows) {
            Long itemId = row.getInventoryItemId();
            Integer requestedQuantity = row.getRequestedQuantity();
            Integer availableQuantity = row.getAvailableQuantity();

            requestedByItem.merge(itemId, requestedQuantity, Integer::sum);
            availableByItem.putIfAbsent(itemId, availableQuantity);
        }

        List<String> violations = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : requestedByItem.entrySet()) {
            Long itemId = entry.getKey();
            Integer totalRequested = entry.getValue();
            Integer availableQuantity = availableByItem.getOrDefault(itemId, 0);

            if (totalRequested > availableQuantity) {
                violations.add(
                        "itemId=%d requested=%d available=%d"
                                .formatted(itemId, totalRequested, availableQuantity)
                );
            }
        }

        if (!violations.isEmpty()) {
            throw new BusinessException(
                    "Insufficient stock for inventory items: " + String.join(", ", violations)
            );
        }

        return requestedByItem;
    }

    private void reserveInventory(Map<Long, Integer> inventoryNeeds) {
        for (Map.Entry<Long, Integer> entry : inventoryNeeds.entrySet()) {
            Long itemId = entry.getKey();
            Integer requestedQuantity = entry.getValue();
            log.debug("Reserving inventory. itemId={}, requestedQuantity={}", itemId, requestedQuantity);
            int updatedRows = inventoryItemRepository.decreaseQuantityIfEnough(
                    itemId,
                    requestedQuantity
            );

            if (updatedRows == 0) {
                log.warn("Inventory reservation failed. itemId={}, requestedQuantity={}", itemId, requestedQuantity);
                throw new BusinessException(
                        "Insufficient stock for inventory item: " + itemId
                );
            }
        }
    }

    private BigDecimal getRequiredVolumeForOrder(Long orderId) {
        OrderVolumeProjection projection = orderRepository
                .findOrderVolumesForScheduling(orderId)
                .orElseThrow(() -> new BusinessException("This order does not exist"));

        if (projection.getStatus() != OrderStatus.APPROVED) {
            throw new BusinessException(
                    "Only approved orders can be scheduled. Invalid order: "
                            + projection.getOrderNumber()
            );
        }

        return projection.getTotalVolume() != null
                ? projection.getTotalVolume()
                : BigDecimal.ZERO;
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }

    private int resolveSchedulingPeriod() {
        List<SystemOption> options =
                systemOptionRepository.findByCodeAndActiveTrue(PERIOD_SCHEDULING_OPTION);

        if (options.isEmpty()) {
            return MAX_AVAILABLE_DAYS;
        }

        String rawValue = options.get(0).getValue();

        int configuredDays;
        try {
            configuredDays = Integer.parseInt(rawValue);
        } catch (NumberFormatException ex) {
            throw new BusinessException(
                    "System option " + PERIOD_SCHEDULING_OPTION + " must contain a valid number"
            );
        }

        if (configuredDays < 1) {
            throw new BusinessException(
                    "System option " + PERIOD_SCHEDULING_OPTION + " must be greater than 0"
            );
        }

        return Math.min(configuredDays, MAX_AVAILABLE_DAYS);
    }
}
