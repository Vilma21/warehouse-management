package com.warehouse.warehouse_management.mapper;

import com.warehouse.warehouse_management.dto.truck.TruckRequest;
import com.warehouse.warehouse_management.dto.truck.TruckResponse;
import com.warehouse.warehouse_management.entity.Truck;
import org.springframework.stereotype.Component;

@Component
public class TruckMapper {

    public TruckResponse toResponse(Truck truck) {
        return TruckResponse.builder()
                .id(truck.getId())
                .chassisNumber(truck.getChassisNumber())
                .licensePlate(truck.getLicensePlate())
                .containerVolume(truck.getContainerVolume())
                .build();
    }

    public Truck toEntity(TruckRequest request) {
        Truck truck = new Truck();
        truck.setChassisNumber(request.getChassisNumber());
        truck.setLicensePlate(request.getLicensePlate());
        truck.setContainerVolume(request.getContainerVolume());
        return truck;
    }
}
