package com.warehouse.warehouse_management.entity.delivery;

import com.warehouse.warehouse_management.entity.Truck;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(
        name = "delivery_trucks",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_delivery_trucks_truck_id_delivery_date",
                        columnNames = {"truck_id", "delivery_date"}
                )
        },
        indexes = {
                @Index(name = "idx_delivery_trucks_delivery_id", columnList = "delivery_id"),
                @Index(name = "idx_delivery_trucks_delivery_date", columnList = "delivery_date")
        }
)
public class DeliveryTruck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false)
    private Delivery delivery;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "truck_id", nullable = false)
    private Truck truck;

    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;
}
