package com.warehouse.warehouse_management.dto.truck;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(name = "TruckRequest", description = "Request object for creating or updating a truck")
public class TruckRequest {

    @NotBlank(message = "Chassis number is required")
    private String chassisNumber;

    @NotBlank(message = "License plate is required")
    private String licensePlate;

    @NotNull(message = "Container volume is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Container volume must be greater than 0")
    private BigDecimal containerVolume;
}
