package com.bz.recipe.service.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Recipe(
    UUID id,
    String name,
    String instructions,
    boolean vegetarian,
    int servings,
    List<RecipeIngredient> ingredients,
    UUID createdBy,
    Instant createdAt,
    Instant updatedAt
) {
}
