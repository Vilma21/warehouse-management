package com.warehouse.warehouse_management.dto.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@Schema(description = "Request payload for scheduling a delivery")
public class ScheduleDeliveryRequest {
    @NotNull(message = "Delivery date is required")
    @FutureOrPresent(message = "Delivery date cannot be in the past")
    private LocalDate deliveryDate;

    @NotEmpty(message = "At least one order must be selected")
    private Set<@NotNull(message = "Order id cannot be null") Long> orderIds;

    @NotEmpty(message = "At least one truck must be selected")
    private Set<@NotNull(message = "Truck id cannot be null") Long> truckIds;
}
