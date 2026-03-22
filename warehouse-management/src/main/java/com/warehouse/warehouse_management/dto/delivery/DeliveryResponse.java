package com.warehouse.warehouse_management.dto.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Schema(description = "Response returned after retrieving or creating a delivery")
public class DeliveryResponse {
    private Long deliveryId;
    private LocalDate deliveryDate;
    private List<Long> orderIds;
    private List<Long> truckIds;
}
