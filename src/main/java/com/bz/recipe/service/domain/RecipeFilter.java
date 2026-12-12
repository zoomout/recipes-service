package com.bz.recipe.service.domain;

import java.util.List;

public record RecipeFilter(
    Boolean vegetarian,
    Integer servings,
    List<String> ingredients,
    String instructionsText
) {
}
