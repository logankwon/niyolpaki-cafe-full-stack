package com.niyolpaki.cafe.menu.dto;

import com.niyolpaki.cafe.menu.entity.DrinkCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MenuDrinkRequest(
        @NotBlank String name,
        @NotNull DrinkCategory category,
        @NotBlank String description,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        boolean available
) {
}
