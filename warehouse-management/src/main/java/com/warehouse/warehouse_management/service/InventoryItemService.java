package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.dto.item.InventoryItemRequest;
import com.warehouse.warehouse_management.dto.item.InventoryItemResponse;

import java.util.List;

public interface InventoryItemService {

    List<InventoryItemResponse> getAllItems();

    InventoryItemResponse getItemById(Long id);

    InventoryItemResponse createItem(InventoryItemRequest request);

    InventoryItemResponse updateItem(Long id, InventoryItemRequest request);

    void deleteItem(Long id);
}
