package com.warehouse.warehouse_management.dto.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@Schema(name = "DeliverySummaryResponse", description = "Response object representing a delivery summary")
public class DeliverySummaryResponse {
    private Long id;
    private LocalDate deliveryDate;
}
