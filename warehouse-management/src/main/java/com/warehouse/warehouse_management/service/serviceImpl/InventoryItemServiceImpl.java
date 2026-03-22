package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.dto.item.InventoryItemRequest;
import com.warehouse.warehouse_management.dto.item.InventoryItemResponse;
import com.warehouse.warehouse_management.entity.InventoryItem;
import com.warehouse.warehouse_management.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management.mapper.ItemMapper;
import com.warehouse.warehouse_management.repository.InventoryItemRepository;
import com.warehouse.warehouse_management.service.InventoryItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Log4j2
@Service
@Transactional
@RequiredArgsConstructor
public class InventoryItemServiceImpl implements InventoryItemService {

    private final InventoryItemRepository inventoryItemRepository;
    private final ItemMapper inventoryItemMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InventoryItemResponse> getAllItems() {
        log.debug("Fetching all inventory items");

        List<InventoryItemResponse> items = inventoryItemRepository.findAll()
                .stream()
                .map(inventoryItemMapper::toResponse)
                .toList();

        log.debug("Fetched {} inventory items", items.size());
        return items;
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryItemResponse getItemById(Long id) {
        log.debug("Fetching inventory item by id={}", id);

        InventoryItem item = findItemById(id);
        InventoryItemResponse response = inventoryItemMapper.toResponse(item);

        log.debug("Inventory item fetched successfully. id={}", id);
        return response;
    }

    @Override
    public InventoryItemResponse createItem(InventoryItemRequest request) {
        log.info("Creating inventory item. itemName={}, quantity={}, unitPrice={}, packageVolume={}",
                request.getItemName(),
                request.getQuantity(),
                request.getUnitPrice(),
                request.getPackageVolume());
        InventoryItem item = inventoryItemMapper.toEntity(request);
        InventoryItem savedItem = inventoryItemRepository.save(item);
        log.info("Inventory item created successfully. id={}, itemName={}",
                savedItem.getId(), savedItem.getItemName());
        return inventoryItemMapper.toResponse(savedItem);
    }

    @Override
    public InventoryItemResponse updateItem(Long id, InventoryItemRequest request) {
        log.info("Updating inventory item. id={}, itemName={}, quantity={}, unitPrice={}, packageVolume={}",
                id,
                request.getItemName(),
                request.getQuantity(),
                request.getUnitPrice(),
                request.getPackageVolume());
        InventoryItem item = findItemById(id);

        item.setItemName(request.getItemName());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(request.getUnitPrice());
        item.setPackageVolume(request.getPackageVolume());

        InventoryItem updatedItem = inventoryItemRepository.save(item);
        log.info("Inventory item updated successfully. id={}, itemName={}",
                updatedItem.getId(), updatedItem.getItemName());
        return inventoryItemMapper.toResponse(updatedItem);
    }

    @Override
    public void deleteItem(Long id) {
        log.info("Deleting inventory item. id={}", id);
        InventoryItem item = findItemById(id);
        inventoryItemRepository.delete(item);
        log.info("Inventory item deleted successfully. id={}, itemName={}",
                item.getId(), item.getItemName());
    }

    private InventoryItem findItemById(Long id) {
        return inventoryItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Inventory item not found. id={}", id);
                    return new ResourceNotFoundException("Inventory item not found with id: " + id);
                });
    }
}