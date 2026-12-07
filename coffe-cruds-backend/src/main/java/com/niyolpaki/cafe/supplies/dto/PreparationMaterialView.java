package com.niyolpaki.cafe.supplies.dto;

import java.math.BigDecimal;

public record PreparationMaterialView(
        Long id,
        String code,
        String name,
        String category,
        String purchaseUnit,
        BigDecimal purchaseAmount,
        BigDecimal purchasePrice,
        BigDecimal usageCost,
        String usageUnit
) {
}
