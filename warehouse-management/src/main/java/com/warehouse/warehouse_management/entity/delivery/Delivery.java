package com.warehouse.warehouse_management.entity.delivery;

import com.warehouse.warehouse_management.entity.order.Order;
import com.warehouse.warehouse_management.entity.Truck;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(
        name = "deliveries",
        indexes = {
                @Index(name = "idx_deliveries_delivery_date", columnList = "delivery_date")
        }
)
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    @OneToMany(mappedBy = "delivery", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryOrder> deliveryOrders = new ArrayList<>();

    @OneToMany(mappedBy = "delivery", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryTruck> deliveryTrucks = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addOrder(Order order) {
        DeliveryOrder deliveryOrder = new DeliveryOrder();
        deliveryOrder.setDelivery(this);
        deliveryOrder.setOrder(order);
        this.deliveryOrders.add(deliveryOrder);
    }

    public void addTruck(Truck truck, LocalDate deliveryDate) {
        DeliveryTruck deliveryTruck = new DeliveryTruck();
        deliveryTruck.setDelivery(this);
        deliveryTruck.setTruck(truck);
        deliveryTruck.setDeliveryDate(deliveryDate);
        this.deliveryTrucks.add(deliveryTruck);
    }
}