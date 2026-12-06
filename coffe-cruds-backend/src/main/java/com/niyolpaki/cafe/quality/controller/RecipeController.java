package com.niyolpaki.cafe.quality.controller;

import com.niyolpaki.cafe.quality.dto.RecipeRequest;
import com.niyolpaki.cafe.quality.dto.RecipeView;
import com.niyolpaki.cafe.quality.service.RecipeService;
import com.niyolpaki.cafe.utilities.ApiEnvelope;
import com.niyolpaki.cafe.utilities.ResponseHandler;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/coffeecore/recipes")
@PreAuthorize("@access.allow('RECETAS')")
public class RecipeController {

    private final RecipeService recipeService;
    private final ResponseHandler responseHandler;

    public RecipeController(RecipeService recipeService, ResponseHandler responseHandler) {
        this.recipeService = recipeService;
        this.responseHandler = responseHandler;
    }

    @GetMapping
    public ResponseEntity<ApiEnvelope<List<RecipeView>>> list() {
        return responseHandler.ok(recipeService.list());
    }

    @PostMapping
    public ResponseEntity<ApiEnvelope<RecipeView>> save(@Valid @RequestBody RecipeRequest request) {
        return responseHandler.ok("Receta guardada", recipeService.save(request));
    }
}
