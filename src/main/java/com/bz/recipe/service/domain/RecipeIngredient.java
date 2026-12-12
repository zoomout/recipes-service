package com.bz.recipe.service.domain;

public record RecipeIngredient(
    String name,
    boolean vegetarian,
    int quantity,
    String unit
) {
}
