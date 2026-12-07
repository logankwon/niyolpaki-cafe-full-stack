package com.niyolpaki.cafe.supplies.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SupplyPurchaseView(
        Long id,
        BigDecimal packQuantity,
        String description,
        String category,
        BigDecimal unitCost,
        BigDecimal amount,
        LocalDate purchasedOn,
        String storeName,
        String discountNote,
        BigDecimal finalCost,
        BigDecimal realPrice,
        BigDecimal pieces,
        BigDecimal pieceCost
) {
}
