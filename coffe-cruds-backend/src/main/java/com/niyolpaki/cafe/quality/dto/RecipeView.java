package com.niyolpaki.cafe.quality.dto;

import java.math.BigDecimal;
import java.util.List;

public record RecipeView(
        Long id,
        Long menuDrinkId,
        String menuDrinkName,
        String extractionMethod,
        String preparationSteps,
        String latteArtNotes,
        BigDecimal costPerServing,
        List<IngredientView> ingredients
) {
    public record IngredientView(
            Long inventoryItemId,
            String name,
            String unit,
            BigDecimal quantity,
            BigDecimal unitCost
    ) {
    }
}
