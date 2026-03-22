package com.warehouse.warehouse_management.dto.order;

import com.warehouse.warehouse_management.dto.delivery.DeliverySummaryResponse;
import com.warehouse.warehouse_management.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response payload containing detailed information about an order")
public class OrderDetailResponse {
    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private LocalDateTime submittedDate;
    private LocalDate deadlineDate;
    private String declineReason;
    private Long clientId;
    private String clientName;
    private String clientEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrderItemResponse> items;
    private DeliverySummaryResponse delivery;
}
