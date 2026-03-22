package com.warehouse.warehouse_management.serviceImpl;

import com.warehouse.warehouse_management.dto.truck.TruckRequest;
import com.warehouse.warehouse_management.dto.truck.TruckResponse;
import com.warehouse.warehouse_management.entity.Truck;
import com.warehouse.warehouse_management.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management.mapper.TruckMapper;
import com.warehouse.warehouse_management.repository.TruckRepository;
import com.warehouse.warehouse_management.service.serviceImpl.TruckServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TruckServiceImplTest {

    @Mock
    private TruckRepository truckRepository;

    @Mock
    private TruckMapper truckMapper;

    @InjectMocks
    private TruckServiceImpl truckService;

    @Test
    void getAllTrucks_shouldReturnAllTrucks() {
        Truck truck1 = new Truck();
        truck1.setId(1L);
        truck1.setChassisNumber("CHS-001");
        truck1.setLicensePlate("AA123BB");
        truck1.setContainerVolume(BigDecimal.valueOf(40.5));

        Truck truck2 = new Truck();
        truck2.setId(2L);
        truck2.setChassisNumber("CHS-002");
        truck2.setLicensePlate("CC456DD");
        truck2.setContainerVolume(BigDecimal.valueOf(55.0));

        TruckResponse response1 = new TruckResponse();
        response1.setId(1L);
        response1.setChassisNumber("CHS-001");
        response1.setLicensePlate("AA123BB");
        response1.setContainerVolume(BigDecimal.valueOf(40.5));

        TruckResponse response2 = new TruckResponse();
        response2.setId(2L);
        response2.setChassisNumber("CHS-002");
        response2.setLicensePlate("CC456DD");
        response2.setContainerVolume(BigDecimal.valueOf(55.0));

        when(truckRepository.findAll()).thenReturn(List.of(truck1, truck2));
        when(truckMapper.toResponse(truck1)).thenReturn(response1);
        when(truckMapper.toResponse(truck2)).thenReturn(response2);

        List<TruckResponse> result = truckService.getAllTrucks();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("CHS-001", result.get(0).getChassisNumber());
        assertEquals("AA123BB", result.get(0).getLicensePlate());
        assertEquals("CHS-002", result.get(1).getChassisNumber());
        assertEquals("CC456DD", result.get(1).getLicensePlate());

        verify(truckRepository).findAll();
        verify(truckMapper).toResponse(truck1);
        verify(truckMapper).toResponse(truck2);
    }

    @Test
    void getTruckById_shouldReturnTruckWhenExists() {
        Truck truck = new Truck();
        truck.setId(1L);
        truck.setChassisNumber("CHS-001");
        truck.setLicensePlate("AA123BB");
        truck.setContainerVolume(BigDecimal.valueOf(40.5));

        TruckResponse response = new TruckResponse();
        response.setId(1L);
        response.setChassisNumber("CHS-001");
        response.setLicensePlate("AA123BB");
        response.setContainerVolume(BigDecimal.valueOf(40.5));

        when(truckRepository.findById(1L)).thenReturn(Optional.of(truck));
        when(truckMapper.toResponse(truck)).thenReturn(response);

        TruckResponse result = truckService.getTruckById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("CHS-001", result.getChassisNumber());
        assertEquals("AA123BB", result.getLicensePlate());
        assertEquals(BigDecimal.valueOf(40.5), result.getContainerVolume());

        verify(truckRepository).findById(1L);
        verify(truckMapper).toResponse(truck);
    }

    @Test
    void getTruckById_shouldThrowWhenTruckNotFound() {
        when(truckRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> truckService.getTruckById(1L));

        verify(truckRepository).findById(1L);
        verify(truckMapper, never()).toResponse(any());
    }

    @Test
    void createTruck_shouldCreateTruckSuccessfully() {
        TruckRequest request = new TruckRequest();
        request.setChassisNumber("CHS-003");
        request.setLicensePlate("EE789FF");
        request.setContainerVolume(BigDecimal.valueOf(60.0));

        Truck truck = new Truck();
        truck.setChassisNumber("CHS-003");
        truck.setLicensePlate("EE789FF");
        truck.setContainerVolume(BigDecimal.valueOf(60.0));

        Truck savedTruck = new Truck();
        savedTruck.setId(1L);
        savedTruck.setChassisNumber("CHS-003");
        savedTruck.setLicensePlate("EE789FF");
        savedTruck.setContainerVolume(BigDecimal.valueOf(60.0));

        TruckResponse response = new TruckResponse();
        response.setId(1L);
        response.setChassisNumber("CHS-003");
        response.setLicensePlate("EE789FF");
        response.setContainerVolume(BigDecimal.valueOf(60.0));

        when(truckMapper.toEntity(request)).thenReturn(truck);
        when(truckRepository.save(truck)).thenReturn(savedTruck);
        when(truckMapper.toResponse(savedTruck)).thenReturn(response);

        TruckResponse result = truckService.createTruck(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("CHS-003", result.getChassisNumber());
        assertEquals("EE789FF", result.getLicensePlate());
        assertEquals(BigDecimal.valueOf(60.0), result.getContainerVolume());

        verify(truckMapper).toEntity(request);
        verify(truckRepository).save(truck);
        verify(truckMapper).toResponse(savedTruck);
    }

    @Test
    void updateTruck_shouldUpdateTruckSuccessfully() {
        Truck existingTruck = new Truck();
        existingTruck.setId(1L);
        existingTruck.setChassisNumber("OLD-CHS");
        existingTruck.setLicensePlate("OLD123");
        existingTruck.setContainerVolume(BigDecimal.valueOf(35.0));

        TruckRequest request = new TruckRequest();
        request.setChassisNumber("NEW-CHS");
        request.setLicensePlate("NEW456");
        request.setContainerVolume(BigDecimal.valueOf(50.0));

        Truck updatedTruck = new Truck();
        updatedTruck.setId(1L);
        updatedTruck.setChassisNumber("NEW-CHS");
        updatedTruck.setLicensePlate("NEW456");
        updatedTruck.setContainerVolume(BigDecimal.valueOf(50.0));

        TruckResponse response = new TruckResponse();
        response.setId(1L);
        response.setChassisNumber("NEW-CHS");
        response.setLicensePlate("NEW456");
        response.setContainerVolume(BigDecimal.valueOf(50.0));

        when(truckRepository.findById(1L)).thenReturn(Optional.of(existingTruck));
        when(truckRepository.save(existingTruck)).thenReturn(updatedTruck);
        when(truckMapper.toResponse(updatedTruck)).thenReturn(response);

        TruckResponse result = truckService.updateTruck(1L, request);

        assertNotNull(result);
        assertEquals("NEW-CHS", result.getChassisNumber());
        assertEquals("NEW456", result.getLicensePlate());
        assertEquals(BigDecimal.valueOf(50.0), result.getContainerVolume());

        assertEquals("NEW-CHS", existingTruck.getChassisNumber());
        assertEquals("NEW456", existingTruck.getLicensePlate());
        assertEquals(BigDecimal.valueOf(50.0), existingTruck.getContainerVolume());

        verify(truckRepository).findById(1L);
        verify(truckRepository).save(existingTruck);
        verify(truckMapper).toResponse(updatedTruck);
    }

    @Test
    void updateTruck_shouldThrowWhenTruckNotFound() {
        TruckRequest request = new TruckRequest();
        request.setChassisNumber("NEW-CHS");
        request.setLicensePlate("NEW456");
        request.setContainerVolume(BigDecimal.valueOf(50.0));

        when(truckRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> truckService.updateTruck(1L, request));

        verify(truckRepository).findById(1L);
        verify(truckRepository, never()).save(any());
        verify(truckMapper, never()).toResponse(any());
    }

    @Test
    void deleteTruck_shouldDeleteTruckSuccessfully() {
        Truck truck = new Truck();
        truck.setId(1L);
        truck.setChassisNumber("CHS-001");
        truck.setLicensePlate("AA123BB");
        truck.setContainerVolume(BigDecimal.valueOf(40.5));

        when(truckRepository.findById(1L)).thenReturn(Optional.of(truck));

        assertDoesNotThrow(() -> truckService.deleteTruck(1L));

        verify(truckRepository).findById(1L);
        verify(truckRepository).delete(truck);
    }

    @Test
    void deleteTruck_shouldThrowWhenTruckNotFound() {
        when(truckRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> truckService.deleteTruck(1L));

        verify(truckRepository).findById(1L);
        verify(truckRepository, never()).delete(any());
    }
}
