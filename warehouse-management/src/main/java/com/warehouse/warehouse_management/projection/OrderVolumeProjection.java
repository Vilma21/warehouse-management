package com.warehouse.warehouse_management.projection;

import com.warehouse.warehouse_management.enums.OrderStatus;

import java.math.BigDecimal;

public interface OrderVolumeProjection {
    Long getId();
    String getOrderNumber();
    OrderStatus getStatus();
    BigDecimal getTotalVolume();
}
