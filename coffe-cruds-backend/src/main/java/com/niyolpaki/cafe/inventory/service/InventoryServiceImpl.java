package com.niyolpaki.cafe.inventory.service;

import com.niyolpaki.cafe.exception.HandledException;
import com.niyolpaki.cafe.inventory.dao.InventoryItemRepository;
import com.niyolpaki.cafe.inventory.dto.InventoryItemRequest;
import com.niyolpaki.cafe.inventory.dto.InventoryItemView;
import com.niyolpaki.cafe.inventory.entity.InventoryItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryItemRepository inventoryItemRepository;

    public InventoryServiceImpl(InventoryItemRepository inventoryItemRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryItemView> list() {
        return inventoryItemRepository.findAllByOrderByCategoryAscNameAsc().stream()
                .map(this::toView)
                .toList();
    }

    @Override
    @Transactional
    public InventoryItemView create(InventoryItemRequest request) {
        inventoryItemRepository.findBySku(request.sku().trim()).ifPresent(existing -> {
            throw new HandledException("SKU_DUPLICADO", "Ya existe un insumo con el SKU " + request.sku());
        });
        InventoryItem item = new InventoryItem();
        apply(item, request);
        return toView(inventoryItemRepository.save(item));
    }

    @Override
    @Transactional
    public InventoryItemView update(Long id, InventoryItemRequest request) {
        InventoryItem item = inventoryItemRepository.findById(id)
                .orElseThrow(() -> new HandledException("INVENTARIO_NO_ENCONTRADO", "El insumo no existe"));
        if (inventoryItemRepository.existsBySkuAndIdNot(request.sku().trim(), id)) {
            throw new HandledException("SKU_DUPLICADO", "Ya existe un insumo con el SKU " + request.sku());
        }
        apply(item, request);
        return toView(item);
    }

    private void apply(InventoryItem item, InventoryItemRequest request) {
        item.setSku(request.sku().trim());
        item.setName(request.name().trim());
        item.setCategory(request.category());
        item.setUnit(request.unit().trim());
        item.setQuantityOnHand(request.quantityOnHand());
        item.setReorderPoint(request.reorderPoint());
        item.setUnitCost(request.unitCost());
        item.setActive(request.active());
    }

    private InventoryItemView toView(InventoryItem item) {
        boolean low = item.getQuantityOnHand().compareTo(item.getReorderPoint()) <= 0;
        return new InventoryItemView(
                item.getId(),
                item.getSku(),
                item.getName(),
                item.getCategory().name(),
                item.getCategory().getLabel(),
                item.getUnit(),
                item.getQuantityOnHand(),
                item.getReorderPoint(),
                item.getUnitCost(),
                item.isActive(),
                low
        );
    }
}
