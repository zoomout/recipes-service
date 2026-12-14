package com.bz.recipe.it.support;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

public class RecipeFixtures {

    private static final String INSTRUCTIONS = "Step one. Step two.";
    private static final int QUANTITY = 100;
    private static final String UNIT = "g";

    private final JdbcTemplate jdbcTemplate;

    public RecipeFixtures(
        JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UUID insertRecipe(
        String name,
        int servings,
        String createdBy,
        List<TestIngredient> ingredients
    ) {
        return insertRecipe(name, servings, INSTRUCTIONS, createdBy, ingredients);
    }

    public UUID insertRecipe(
        String name,
        int servings,
        String instructions,
        String createdBy,
        List<TestIngredient> ingredients
    ) {
        var id = UUID.randomUUID();
        jdbcTemplate.update(
            """
                INSERT INTO recipe (id, name, instructions, servings, created_by, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            id,
            name,
            instructions,
            servings,
            UUID.fromString(createdBy)
        );
        for (int position = 0; position < ingredients.size(); position++) {
            var ingredient = ingredients.get(position);
            jdbcTemplate.update(
                """
                    INSERT INTO recipe_ingredient (recipe_id, ingredient, vegetarian, quantity, unit, position)
                    VALUES (?, ?, ?, ?, ?, ?)""",
                id,
                ingredient.name(),
                ingredient.vegetarian(),
                QUANTITY,
                UNIT,
                position
            );
        }
        return id;
    }

    public int countRecipes(
        UUID id
    ) {
        return count("SELECT count(*) FROM recipe WHERE id = ?", id);
    }

    public int countRecipesNamed(
        String name
    ) {
        return count("SELECT count(*) FROM recipe WHERE name = ?", name);
    }

    public String nameOf(
        UUID id
    ) {
        return jdbcTemplate.queryForObject("SELECT name FROM recipe WHERE id = ?", String.class, id);
    }

    private int count(
        String sql,
        Object argument
    ) {
        var count = jdbcTemplate.queryForObject(sql, Integer.class, argument);
        return count == null ? 0 : count;
    }
}
