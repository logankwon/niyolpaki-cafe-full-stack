package com.niyolpaki.cafe.quality.service;

import com.niyolpaki.cafe.quality.dto.RecipeRequest;
import com.niyolpaki.cafe.quality.dto.RecipeView;

import java.util.List;

public interface RecipeService {
    List<RecipeView> list();
    RecipeView save(RecipeRequest request);
}
