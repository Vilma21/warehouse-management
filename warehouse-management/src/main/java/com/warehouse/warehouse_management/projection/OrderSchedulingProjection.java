package com.warehouse.warehouse_management.projection;

import com.warehouse.warehouse_management.enums.OrderStatus;

import java.math.BigDecimal;

public interface OrderSchedulingProjection {
    Long getOrderId();

    String getOrderNumber();

    OrderStatus getOrderStatus();

    Long getInventoryItemId();

    Integer getRequestedQuantity();

    Integer getAvailableQuantity();

    BigDecimal getPackageVolume();
}
