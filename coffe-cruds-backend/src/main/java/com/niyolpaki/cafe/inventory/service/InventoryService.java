package com.niyolpaki.cafe.inventory.service;

import com.niyolpaki.cafe.inventory.dto.InventoryItemRequest;
import com.niyolpaki.cafe.inventory.dto.InventoryItemView;

import java.util.List;

public interface InventoryService {
    List<InventoryItemView> list();
    InventoryItemView create(InventoryItemRequest request);
    InventoryItemView update(Long id, InventoryItemRequest request);
}
