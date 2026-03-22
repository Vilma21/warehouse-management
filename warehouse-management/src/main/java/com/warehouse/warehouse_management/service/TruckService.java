package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.dto.truck.TruckRequest;
import com.warehouse.warehouse_management.dto.truck.TruckResponse;

import java.util.List;

public interface TruckService {
    List<TruckResponse> getAllTrucks();
    TruckResponse getTruckById(Long id);
    TruckResponse createTruck(TruckRequest request);
    TruckResponse updateTruck(Long id, TruckRequest request);
    void deleteTruck(Long id);
}
