package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.dto.truck.TruckRequest;
import com.warehouse.warehouse_management.dto.truck.TruckResponse;
import com.warehouse.warehouse_management.entity.Truck;
import com.warehouse.warehouse_management.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management.mapper.TruckMapper;
import com.warehouse.warehouse_management.repository.TruckRepository;
import com.warehouse.warehouse_management.service.TruckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class TruckServiceImpl implements TruckService {

    private final TruckRepository truckRepository;
    private final TruckMapper truckMapper;

    @Override
    public List<TruckResponse> getAllTrucks() {
        log.debug("Fetching all trucks");
        List<TruckResponse> trucks = truckRepository.findAll()
                .stream()
                .map(truckMapper::toResponse)
                .toList();

        log.debug("Fetched {} trucks", trucks.size());
        return trucks;
    }

    @Override
    public TruckResponse getTruckById(Long id) {
        log.debug("Fetching truck by id={}", id);

        Truck truck = truckRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Truck not found. id={}", id);
                    return new ResourceNotFoundException("Truck not found with id: " + id);
                });

        log.debug("Truck fetched successfully. id={}", id);
        return truckMapper.toResponse(truck);
    }

    @Override
    public TruckResponse createTruck(TruckRequest request) {
        log.info("Creating truck. chassisNumber={}, licensePlate={}, containerVolume={}",
                request.getChassisNumber(),
                request.getLicensePlate(),
                request.getContainerVolume());
        Truck truck = truckMapper.toEntity(request);
        Truck savedTruck = truckRepository.save(truck);
        log.info("Truck created successfully. id={}, chassisNumber={}, licensePlate={}",
                savedTruck.getId(),
                savedTruck.getChassisNumber(),
                savedTruck.getLicensePlate());
        return truckMapper.toResponse(savedTruck);
    }

    @Override
    public TruckResponse updateTruck(Long id, TruckRequest request) {
        log.info("Updating truck. id={}, chassisNumber={}, licensePlate={}, containerVolume={}",
                id,
                request.getChassisNumber(),
                request.getLicensePlate(),
                request.getContainerVolume());
        Truck truck = findTruckById(id);

        truck.setChassisNumber(request.getChassisNumber());
        truck.setLicensePlate(request.getLicensePlate());
        truck.setContainerVolume(request.getContainerVolume());

        Truck updatedTruck = truckRepository.save(truck);
        log.info("Truck updated successfully. id={}, chassisNumber={}, licensePlate={}",
                updatedTruck.getId(),
                updatedTruck.getChassisNumber(),
                updatedTruck.getLicensePlate());
        return truckMapper.toResponse(updatedTruck);
    }

    @Override
    public void deleteTruck(Long id) {
        log.info("Deleting truck. id={}", id);

        Truck truck = findTruckById(id);
        truckRepository.delete(truck);

        log.info("Truck deleted successfully. id={}, chassisNumber={}, licensePlate={}",
                truck.getId(),
                truck.getChassisNumber(),
                truck.getLicensePlate());
    }

    private Truck findTruckById(Long id) {
        return truckRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Truck not found. id={}", id);
                    return new ResourceNotFoundException("Truck not found with id: " + id);
                });
    }
}
