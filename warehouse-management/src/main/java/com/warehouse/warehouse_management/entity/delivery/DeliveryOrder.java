package com.warehouse.warehouse_management.entity.delivery;

import com.warehouse.warehouse_management.entity.order.Order;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "delivery_orders",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_delivery_orders_order_id", columnNames = {"order_id"})
        },
        indexes = {
                @Index(name = "idx_delivery_orders_delivery_id", columnList = "delivery_id")
        }
)
public class DeliveryOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false)
    private Delivery delivery;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
}
