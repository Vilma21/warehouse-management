package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update InventoryItem i
        set i.quantity = i.quantity - :requestedQuantity
        where i.id = :itemId
          and i.quantity >= :requestedQuantity
    """)
    int decreaseQuantityIfEnough(@Param("itemId") Long itemId,
                                 @Param("requestedQuantity") Integer requestedQuantity);
}
