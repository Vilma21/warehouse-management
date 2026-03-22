package com.warehouse.warehouse_management.entity.order;

import com.warehouse.warehouse_management.entity.user.User;
import com.warehouse.warehouse_management.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "orders")
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true, length = 50)
    private String orderNumber;

    @Column(name = "submitted_date")
    private LocalDateTime submittedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(name = "deadline_date")
    private LocalDate deadlineDate;

    @Column(name = "decline_reason", length = 255)
    private String declineReason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) {
            this.status = OrderStatus.CREATED;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isEditable() {
        return this.status == OrderStatus.CREATED || this.status == OrderStatus.DECLINED;
    }

    public boolean isSubmittable() {
        return this.status == OrderStatus.CREATED || this.status == OrderStatus.DECLINED;
    }

    public boolean isCancelable() {
        return this.status != OrderStatus.FULFILLED
                && this.status != OrderStatus.UNDER_DELIVERY
                && this.status != OrderStatus.CANCELED;
    }

    public boolean canBeApproved() {
        return this.status == OrderStatus.AWAITING_APPROVAL;
    }

    public boolean canBeDeclined() {
        return this.status == OrderStatus.AWAITING_APPROVAL;
    }

    public void addItem(OrderItem item) {
        item.setOrder(this);
        this.items.add(item);
    }

    public void removeItem(OrderItem item) {
        this.items.remove(item);
        item.setOrder(null);
    }
}
