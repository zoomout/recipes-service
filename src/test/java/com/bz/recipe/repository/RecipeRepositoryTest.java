package com.bz.recipe.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.bz.recipe.repository.entity.RecipeEntity;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class RecipeRepositoryTest {

    private static final UUID USER_A = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1");

    @Autowired
    private RecipeRepository recipeRepository;

    @Test
    void savesAndRetrievesRecipe() {
        var recipe = new RecipeEntity();
        recipe.setName("Pancakes");
        recipe.setInstructions("Mix the ingredients and bake in the oven.");
        recipe.setServings(4);
        recipe.setCreatedBy(USER_A);

        var saved = recipeRepository.saveAndFlush(recipe);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();

        var found = recipeRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getName()).isEqualTo("Pancakes");
        assertThat(found.getInstructions()).isEqualTo("Mix the ingredients and bake in the oven.");
        assertThat(found.getServings()).isEqualTo(4);
        assertThat(found.getCreatedBy()).isEqualTo(USER_A);
    }
}
