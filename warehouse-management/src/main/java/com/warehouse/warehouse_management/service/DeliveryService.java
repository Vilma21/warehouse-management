package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.dto.delivery.ScheduleDeliveryRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface DeliveryService {
    Long scheduleDelivery(ScheduleDeliveryRequest request);

    Set<LocalDate> getAvailableDates(Long orderId);

    void fulfillDueDeliveries();
}
