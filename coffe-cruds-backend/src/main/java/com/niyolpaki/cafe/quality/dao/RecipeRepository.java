package com.niyolpaki.cafe.quality.dao;

import com.niyolpaki.cafe.quality.entity.Recipe;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    @EntityGraph(attributePaths = {"menuDrink", "ingredients", "ingredients.inventoryItem"})
    List<Recipe> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"menuDrink", "ingredients", "ingredients.inventoryItem"})
    Optional<Recipe> findByMenuDrinkId(Long menuDrinkId);
}
