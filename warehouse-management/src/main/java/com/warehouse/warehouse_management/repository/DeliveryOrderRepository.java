package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.dto.delivery.DeliverySummaryResponse;
import com.warehouse.warehouse_management.entity.delivery.DeliveryOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeliveryOrderRepository extends JpaRepository<DeliveryOrder, Long> {
    @Query("""
        select d.id as id,
               d.deliveryDate as deliveryDate
        from DeliveryOrder dor
        join dor.delivery d
        where dor.order.id = :orderId
    """)
    DeliverySummaryResponse findDetailedByOrderId(@Param("orderId") Long orderId);
}
