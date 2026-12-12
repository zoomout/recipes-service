package com.bz.recipe.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record IngredientEmbeddable(
    @Column(name = "ingredient", nullable = false) String name,

    @Column(name = "vegetarian", nullable = false) boolean vegetarian,

    @Column(name = "quantity", nullable = false) int quantity,

    @Column(name = "unit", nullable = false) String unit
) {
}
