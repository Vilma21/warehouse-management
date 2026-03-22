package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.delivery.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    @Query("""
        select d
        from Delivery d
        where d.deliveryDate <= :today
    """)
    List<Delivery> findDueDeliveries(@Param("today") LocalDate today);
}
