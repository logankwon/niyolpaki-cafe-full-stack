package com.niyolpaki.cafe.inventory.dto;

import java.math.BigDecimal;

public record InventoryItemView(
        Long id,
        String sku,
        String name,
        String category,
        String categoryLabel,
        String unit,
        BigDecimal quantityOnHand,
        BigDecimal reorderPoint,
        BigDecimal unitCost,
        boolean active,
        boolean lowStock
) {
}
