package com.niyolpaki.cafe.supplies.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PreparationMaterialRequest(
        @NotBlank String code,
        @NotBlank String name,
        @NotBlank String category,
        @NotBlank String purchaseUnit,
        @NotNull @DecimalMin("0.0") BigDecimal purchaseAmount,
        @NotNull @DecimalMin("0.0") BigDecimal purchasePrice,
        @NotNull @DecimalMin("0.0") BigDecimal usageCost,
        @NotBlank String usageUnit
) {
}
