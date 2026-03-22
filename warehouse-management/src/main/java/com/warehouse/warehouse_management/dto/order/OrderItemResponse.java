package com.warehouse.warehouse_management.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Response payload containing detailed information about an order item")
public class OrderItemResponse {
    private Long id;
    private Long inventoryItemId;
    private String itemName;
    private Integer requestedQuantity;
    private BigDecimal unitPrice;
    private BigDecimal packageVolume;
}
