package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.order.Order;
import com.warehouse.warehouse_management.enums.OrderStatus;
import com.warehouse.warehouse_management.projection.OrderSchedulingProjection;
import com.warehouse.warehouse_management.projection.OrderVolumeProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdAndClientId(Long orderId, Long clientId);

    List<Order> findByClientId(Long clientId);

    List<Order> findByClientIdAndStatus(Long clientId, OrderStatus status);

    boolean existsByOrderNumber(String orderNumber);

    List<Order> findByStatusOrderBySubmittedDateDesc(OrderStatus status);

    List<Order> findAllByOrderBySubmittedDateDesc();

    @Query("""
        select distinct o
        from Order o
        join fetch o.client
        join fetch o.items i
        join fetch i.inventoryItem
        where o.id = :id
    """)
    Optional<Order> findDetailedById(@Param("id") Long id);

    @Query("""
        select
            o.id as orderId,
            o.orderNumber as orderNumber,
            o.status as status,
            coalesce(sum(item.packageVolume * oi.requestedQuantity), 0) as totalVolume
        from Order o
        join o.items oi
        join oi.inventoryItem item
        where o.id = :orderId
        group by o.id, o.orderNumber, o.status
    """)
    Optional<OrderVolumeProjection> findOrderVolumesForScheduling(@Param("orderId") Long orderId);

    @Query("""
        select
            o.id as orderId,
            o.orderNumber as orderNumber,
            o.status as orderStatus,
            item.id as inventoryItemId,
            oi.requestedQuantity as requestedQuantity,
            item.quantity as availableQuantity,
            item.packageVolume as packageVolume
        from Order o
        join o.items oi
        join oi.inventoryItem item
        where o.id in :orderIds
    """)
    List<OrderSchedulingProjection> findSchedulingRows(@Param("orderIds") Collection<Long> orderIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Order o
        set o.status = :status
        where o.id in :orderIds
    """)
    int updateStatusByIds(@Param("orderIds") Collection<Long> orderIds,
                          @Param("status") OrderStatus status);
}
