package com.bz.recipe.it.support;

import java.util.List;
import java.util.Map;

public final class RecipeBodies {

    private RecipeBodies() {
    }

    public static Map<String, Object> ingredient(
        String name,
        boolean vegetarian
    ) {
        return Map.of("name", name, "vegetarian", vegetarian, "quantity", 100, "unit", "g");
    }

    public static Map<String, Object> recipeBody(
        String name,
        int servings,
        List<Map<String, Object>> ingredients
    ) {
        return Map.of(
            "name",
            name,
            "instructions",
            "Step one. Step two.",
            "servings",
            servings,
            "ingredients",
            ingredients
        );
    }
}
