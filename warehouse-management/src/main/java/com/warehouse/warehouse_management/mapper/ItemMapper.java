package com.warehouse.warehouse_management.mapper;

import com.warehouse.warehouse_management.dto.item.InventoryItemRequest;
import com.warehouse.warehouse_management.dto.item.InventoryItemResponse;
import com.warehouse.warehouse_management.entity.InventoryItem;
import org.springframework.stereotype.Component;

@Component
public class ItemMapper {

    public InventoryItemResponse toResponse(InventoryItem item) {
        return InventoryItemResponse.builder()
                .id(item.getId())
                .itemName(item.getItemName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .packageVolume(item.getPackageVolume())
                .build();
    }

    public InventoryItem toEntity(InventoryItemRequest request) {
        InventoryItem item = new InventoryItem();
        item.setItemName(request.getItemName());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(request.getUnitPrice());
        item.setPackageVolume(request.getPackageVolume());
        return item;
    }

}
