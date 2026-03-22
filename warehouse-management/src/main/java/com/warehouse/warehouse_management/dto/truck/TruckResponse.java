package com.warehouse.warehouse_management.dto.truck;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "TruckResponse", description = "Response object representing truck details")
public class TruckResponse {
    private Long id;
    private String chassisNumber;
    private String licensePlate;
    private BigDecimal containerVolume;
}
