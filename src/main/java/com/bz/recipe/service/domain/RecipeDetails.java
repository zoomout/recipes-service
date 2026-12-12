package com.bz.recipe.service.domain;

import java.util.List;

public record RecipeDetails(
    String name,
    String instructions,
    int servings,
    List<RecipeIngredient> ingredients
) {
}
