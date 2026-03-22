package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.Truck;
import com.warehouse.warehouse_management.projection.TruckCapacityProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface TruckRepository extends JpaRepository<Truck, Long> {

    @Query("""
        select coalesce(sum(t.containerVolume), 0)
        from Truck t
        where not exists (
            select 1
            from DeliveryTruck dt
            where dt.truck.id = t.id
              and dt.deliveryDate = :deliveryDate
        )
    """)
    BigDecimal findAvailableCapacityByDate(@Param("deliveryDate") LocalDate deliveryDate);

    @Query("""
        select dt.truck.id
        from DeliveryTruck dt
        where dt.deliveryDate = :deliveryDate
          and dt.truck.id in :truckIds
    """)
    List<Long> findUnavailableTruckIds(
            @Param("deliveryDate") LocalDate deliveryDate,
            @Param("truckIds") Collection<Long> truckIds
    );

    @Query("""
        select
            t.id as truckId,
            t.licensePlate as licensePlate,
            t.containerVolume as containerVolume
        from Truck t
        where t.id in :truckIds
    """)
    List<TruckCapacityProjection> findSchedulingRows(@Param("truckIds") Collection<Long> truckIds);
}