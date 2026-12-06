package com.niyolpaki.cafe.quality.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record RecipeRequest(
        @NotNull Long menuDrinkId,
        @NotBlank String extractionMethod,
        @NotBlank String preparationSteps,
        String latteArtNotes,
        @NotNull @Valid List<IngredientLine> ingredients
) {
    public record IngredientLine(
            @NotNull Long inventoryItemId,
            @NotNull @DecimalMin("0.001") BigDecimal quantity
    ) {
    }
}
