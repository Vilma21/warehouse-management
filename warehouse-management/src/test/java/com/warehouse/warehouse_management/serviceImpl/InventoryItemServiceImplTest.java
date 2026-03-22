package com.warehouse.warehouse_management.serviceImpl;

import com.warehouse.warehouse_management.dto.item.InventoryItemRequest;
import com.warehouse.warehouse_management.dto.item.InventoryItemResponse;
import com.warehouse.warehouse_management.entity.InventoryItem;
import com.warehouse.warehouse_management.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management.mapper.ItemMapper;
import com.warehouse.warehouse_management.repository.InventoryItemRepository;
import com.warehouse.warehouse_management.service.serviceImpl.InventoryItemServiceImpl;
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
class InventoryItemServiceImplTest {

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private ItemMapper inventoryItemMapper;

    @InjectMocks
    private InventoryItemServiceImpl inventoryItemService;

    @Test
    void getAllItems_shouldReturnAllItems() {
        InventoryItem item1 = new InventoryItem();
        item1.setId(1L);
        item1.setItemName("Laptop");

        InventoryItem item2 = new InventoryItem();
        item2.setId(2L);
        item2.setItemName("Mouse");

        InventoryItemResponse response1 = new InventoryItemResponse();
        response1.setId(1L);
        response1.setItemName("Laptop");

        InventoryItemResponse response2 = new InventoryItemResponse();
        response2.setId(2L);
        response2.setItemName("Mouse");

        when(inventoryItemRepository.findAll()).thenReturn(List.of(item1, item2));
        when(inventoryItemMapper.toResponse(item1)).thenReturn(response1);
        when(inventoryItemMapper.toResponse(item2)).thenReturn(response2);

        List<InventoryItemResponse> result = inventoryItemService.getAllItems();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Laptop", result.get(0).getItemName());
        assertEquals("Mouse", result.get(1).getItemName());

        verify(inventoryItemRepository).findAll();
        verify(inventoryItemMapper).toResponse(item1);
        verify(inventoryItemMapper).toResponse(item2);
    }

    @Test
    void getItemById_shouldReturnItemWhenExists() {
        InventoryItem item = new InventoryItem();
        item.setId(1L);
        item.setItemName("Laptop");

        InventoryItemResponse response = new InventoryItemResponse();
        response.setId(1L);
        response.setItemName("Laptop");

        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(inventoryItemMapper.toResponse(item)).thenReturn(response);

        InventoryItemResponse result = inventoryItemService.getItemById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getItemName());

        verify(inventoryItemRepository).findById(1L);
        verify(inventoryItemMapper).toResponse(item);
    }

    @Test
    void getItemById_shouldThrowWhenItemNotFound() {
        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> inventoryItemService.getItemById(1L));

        verify(inventoryItemRepository).findById(1L);
        verify(inventoryItemMapper, never()).toResponse(any());
    }

    @Test
    void createItem_shouldCreateItemSuccessfully() {
        InventoryItemRequest request = new InventoryItemRequest();
        request.setItemName("Keyboard");
        request.setQuantity(10);
        request.setUnitPrice(BigDecimal.valueOf(25.50));
        request.setPackageVolume(BigDecimal.valueOf(1.2));

        InventoryItem item = new InventoryItem();
        item.setItemName("Keyboard");
        item.setQuantity(10);
        item.setUnitPrice(BigDecimal.valueOf(25.50));
        item.setPackageVolume(BigDecimal.valueOf(1.2));

        InventoryItem savedItem = new InventoryItem();
        savedItem.setId(1L);
        savedItem.setItemName("Keyboard");
        savedItem.setQuantity(10);
        savedItem.setUnitPrice(BigDecimal.valueOf(25.50));
        savedItem.setPackageVolume(BigDecimal.valueOf(1.2));

        InventoryItemResponse response = new InventoryItemResponse();
        response.setId(1L);
        response.setItemName("Keyboard");
        response.setQuantity(10);
        response.setUnitPrice(BigDecimal.valueOf(25.50));
        response.setPackageVolume(BigDecimal.valueOf(1.2));

        when(inventoryItemMapper.toEntity(request)).thenReturn(item);
        when(inventoryItemRepository.save(item)).thenReturn(savedItem);
        when(inventoryItemMapper.toResponse(savedItem)).thenReturn(response);

        InventoryItemResponse result = inventoryItemService.createItem(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Keyboard", result.getItemName());

        verify(inventoryItemMapper).toEntity(request);
        verify(inventoryItemRepository).save(item);
        verify(inventoryItemMapper).toResponse(savedItem);
    }

    @Test
    void updateItem_shouldUpdateItemSuccessfully() {
        InventoryItem existingItem = new InventoryItem();
        existingItem.setId(1L);
        existingItem.setItemName("Old Keyboard");
        existingItem.setQuantity(5);
        existingItem.setUnitPrice(BigDecimal.valueOf(20.00));
        existingItem.setPackageVolume(BigDecimal.valueOf(1.0));

        InventoryItemRequest request = new InventoryItemRequest();
        request.setItemName("New Keyboard");
        request.setQuantity(15);
        request.setUnitPrice(BigDecimal.valueOf(30.00));
        request.setPackageVolume(BigDecimal.valueOf(1.5));

        InventoryItem updatedItem = new InventoryItem();
        updatedItem.setId(1L);
        updatedItem.setItemName("New Keyboard");
        updatedItem.setQuantity(15);
        updatedItem.setUnitPrice(BigDecimal.valueOf(30.00));
        updatedItem.setPackageVolume(BigDecimal.valueOf(1.5));

        InventoryItemResponse response = new InventoryItemResponse();
        response.setId(1L);
        response.setItemName("New Keyboard");
        response.setQuantity(15);
        response.setUnitPrice(BigDecimal.valueOf(30.00));
        response.setPackageVolume(BigDecimal.valueOf(1.5));

        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(existingItem));
        when(inventoryItemRepository.save(existingItem)).thenReturn(updatedItem);
        when(inventoryItemMapper.toResponse(updatedItem)).thenReturn(response);

        InventoryItemResponse result = inventoryItemService.updateItem(1L, request);

        assertNotNull(result);
        assertEquals("New Keyboard", result.getItemName());
        assertEquals(15, result.getQuantity());

        assertEquals("New Keyboard", existingItem.getItemName());
        assertEquals(15, existingItem.getQuantity());
        assertEquals(BigDecimal.valueOf(30.00), existingItem.getUnitPrice());
        assertEquals(BigDecimal.valueOf(1.5), existingItem.getPackageVolume());

        verify(inventoryItemRepository).findById(1L);
        verify(inventoryItemRepository).save(existingItem);
        verify(inventoryItemMapper).toResponse(updatedItem);
    }

    @Test
    void updateItem_shouldThrowWhenItemNotFound() {
        InventoryItemRequest request = new InventoryItemRequest();
        request.setItemName("Updated Item");

        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> inventoryItemService.updateItem(1L, request));

        verify(inventoryItemRepository).findById(1L);
        verify(inventoryItemRepository, never()).save(any());
    }

    @Test
    void deleteItem_shouldDeleteItemSuccessfully() {
        InventoryItem item = new InventoryItem();
        item.setId(1L);
        item.setItemName("Keyboard");

        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertDoesNotThrow(() -> inventoryItemService.deleteItem(1L));

        verify(inventoryItemRepository).findById(1L);
        verify(inventoryItemRepository).delete(item);
    }

    @Test
    void deleteItem_shouldThrowWhenItemNotFound() {
        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> inventoryItemService.deleteItem(1L));

        verify(inventoryItemRepository).findById(1L);
        verify(inventoryItemRepository, never()).delete(any());
    }
}
