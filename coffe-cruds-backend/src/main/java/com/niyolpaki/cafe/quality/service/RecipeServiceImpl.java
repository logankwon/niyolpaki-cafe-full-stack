package com.niyolpaki.cafe.quality.service;

import com.niyolpaki.cafe.exception.HandledException;
import com.niyolpaki.cafe.inventory.dao.InventoryItemRepository;
import com.niyolpaki.cafe.inventory.entity.InventoryItem;
import com.niyolpaki.cafe.menu.dao.MenuDrinkRepository;
import com.niyolpaki.cafe.menu.entity.MenuDrink;
import com.niyolpaki.cafe.quality.dao.RecipeRepository;
import com.niyolpaki.cafe.quality.dto.RecipeRequest;
import com.niyolpaki.cafe.quality.dto.RecipeView;
import com.niyolpaki.cafe.quality.entity.Recipe;
import com.niyolpaki.cafe.quality.entity.RecipeIngredient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final MenuDrinkRepository menuDrinkRepository;
    private final InventoryItemRepository inventoryItemRepository;

    public RecipeServiceImpl(
            RecipeRepository recipeRepository,
            MenuDrinkRepository menuDrinkRepository,
            InventoryItemRepository inventoryItemRepository
    ) {
        this.recipeRepository = recipeRepository;
        this.menuDrinkRepository = menuDrinkRepository;
        this.inventoryItemRepository = inventoryItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecipeView> list() {
        return recipeRepository.findAllByOrderByIdAsc().stream().map(this::toView).toList();
    }

    @Override
    @Transactional
    public RecipeView save(RecipeRequest request) {
        MenuDrink drink = menuDrinkRepository.findById(request.menuDrinkId())
                .orElseThrow(() -> new HandledException("BEBIDA_NO_ENCONTRADA", "La bebida de la receta no existe"));
        Recipe recipe = recipeRepository.findByMenuDrinkId(drink.getId()).orElseGet(Recipe::new);
        recipe.setMenuDrink(drink);
        recipe.setExtractionMethod(request.extractionMethod().trim());
        recipe.setPreparationSteps(request.preparationSteps().trim());
        recipe.setLatteArtNotes(request.latteArtNotes() == null ? "" : request.latteArtNotes().trim());
        recipe.getIngredients().clear();
        for (RecipeRequest.IngredientLine line : request.ingredients()) {
            InventoryItem item = inventoryItemRepository.findById(line.inventoryItemId())
                    .orElseThrow(() -> new HandledException("INVENTARIO_NO_ENCONTRADO", "Un insumo de la receta no existe"));
            RecipeIngredient ingredient = new RecipeIngredient();
            ingredient.setRecipe(recipe);
            ingredient.setInventoryItem(item);
            ingredient.setQuantity(line.quantity());
            recipe.getIngredients().add(ingredient);
        }
        return toView(recipeRepository.save(recipe));
    }

    private RecipeView toView(Recipe recipe) {
        List<RecipeView.IngredientView> ingredients = recipe.getIngredients().stream()
                .map(line -> new RecipeView.IngredientView(
                        line.getInventoryItem().getId(),
                        line.getInventoryItem().getName(),
                        line.getInventoryItem().getUnit(),
                        line.getQuantity(),
                        line.getInventoryItem().getUnitCost()
                ))
                .toList();
        BigDecimal cost = ingredients.stream()
                .map(line -> line.quantity().multiply(line.unitCost()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return new RecipeView(
                recipe.getId(),
                recipe.getMenuDrink().getId(),
                recipe.getMenuDrink().getName(),
                recipe.getExtractionMethod(),
                recipe.getPreparationSteps(),
                recipe.getLatteArtNotes(),
                cost,
                ingredients
        );
    }
}
