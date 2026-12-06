package com.niyolpaki.cafe.inventory.dto;

import com.niyolpaki.cafe.inventory.entity.InventoryCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record InventoryItemRequest(
        @NotBlank String sku,
        @NotBlank String name,
        @NotNull InventoryCategory category,
        @NotBlank String unit,
        @NotNull @DecimalMin("0.0") BigDecimal quantityOnHand,
        @NotNull @DecimalMin("0.0") BigDecimal reorderPoint,
        @NotNull @DecimalMin("0.0") BigDecimal unitCost,
        boolean active
) {
}
