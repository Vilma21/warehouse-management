package com.warehouse.warehouse_management.projection;

import java.math.BigDecimal;

public interface TruckCapacityProjection {
    Long getTruckId();
    BigDecimal getContainerVolume();
}
