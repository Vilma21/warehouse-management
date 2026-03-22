package com.warehouse.warehouse_management.dto.order;

import com.warehouse.warehouse_management.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Response payload containing basic information about an order")
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private LocalDate deadlineDate;
    private String declineReason;
    private LocalDateTime submittedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrderItemResponse> items;
}
