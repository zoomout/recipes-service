package com.bz.recipe.it.support;

/**
 * Ingredient of a database fixture.
 */
public record TestIngredient(
    String name,
    boolean vegetarian
) {

    public static TestIngredient veg(
        String name
    ) {
        return new TestIngredient(name, true);
    }

    public static TestIngredient nonVeg(
        String name
    ) {
        return new TestIngredient(name, false);
    }
}
