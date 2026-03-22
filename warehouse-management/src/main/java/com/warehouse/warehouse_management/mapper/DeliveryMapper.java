package com.warehouse.warehouse_management.mapper;

import com.warehouse.warehouse_management.dto.delivery.DeliverySummaryResponse;
import com.warehouse.warehouse_management.entity.delivery.Delivery;
import org.springframework.stereotype.Component;

@Component
public class DeliveryMapper {

    public DeliverySummaryResponse toSummaryResponse(Delivery delivery) {
        return DeliverySummaryResponse.builder()
                .id(delivery.getId())
                .deliveryDate(delivery.getDeliveryDate())
                .build();
    }
}
