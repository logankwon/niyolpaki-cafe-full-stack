package com.niyolpaki.cafe.supplies.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SupplyPurchaseRequest(
        @NotNull @DecimalMin("0.0") BigDecimal packQuantity,
        @NotBlank String description,
        @NotBlank String category,
        @NotNull @DecimalMin("0.0") BigDecimal unitCost,
        @NotNull @DecimalMin("0.0") BigDecimal amount,
        @NotNull LocalDate purchasedOn,
        @NotBlank String storeName,
        String discountNote,
        @NotNull @DecimalMin("0.0") BigDecimal finalCost,
        @NotNull @DecimalMin("0.0") BigDecimal realPrice,
        @NotNull @DecimalMin("0.0") BigDecimal pieces,
        @NotNull @DecimalMin("0.0") BigDecimal pieceCost
) {
}
