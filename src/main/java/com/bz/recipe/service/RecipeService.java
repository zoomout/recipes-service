package com.bz.recipe.service;

import com.bz.recipe.repository.RecipeRepository;
import com.bz.recipe.repository.entity.IngredientEmbeddable;
import com.bz.recipe.repository.entity.RecipeEntity;
import com.bz.recipe.service.domain.Recipe;
import com.bz.recipe.service.domain.RecipeDetails;
import com.bz.recipe.service.domain.RecipeFilter;
import com.bz.recipe.service.domain.RecipeIngredient;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final RecipeEntityMapper entityMapper;

    @Transactional
    public Recipe create(
        RecipeDetails details
    ) {
        var recipe = new RecipeEntity();
        applyDetails(recipe, details);
        var saved = recipeRepository.saveAndFlush(recipe);
        log.info("Recipe {} created", saved.getId());
        return entityMapper.toDomain(saved);
    }

    @Transactional(readOnly = true)
    public Recipe get(
        UUID id
    ) {
        var recipe = recipeRepository.findById(id).orElseThrow();
        log.info("Recipe {} read", id);
        return entityMapper.toDomain(recipe);
    }

    //TODO
    public List<Recipe> getRecipes(
        RecipeFilter filter
    ) {
        log.info("Recipe search with {}", filter);
        throw new UnsupportedOperationException("TODO");
    }

    //TODO
    public void delete(
        UUID id
    ) {
        log.info("Recipe {} deleted", id);
        throw new UnsupportedOperationException("TODO");
    }

    //TODO
    public Recipe update(
        UUID id,
        RecipeDetails details
    ) {
        log.info("Recipe {} updated", id);
        throw new UnsupportedOperationException("TODO");
    }

    private static void applyDetails(
        RecipeEntity recipe,
        RecipeDetails details
    ) {
        recipe.setName(details.name());
        recipe.setInstructions(details.instructions());
        recipe.setServings(details.servings());
        recipe.setIngredients(normalize(details.ingredients()));
    }

    private static List<IngredientEmbeddable> normalize(
        List<RecipeIngredient> ingredients
    ) {
        var seenNames = new HashSet<String>();
        var normalized = new ArrayList<IngredientEmbeddable>();
        for (var ingredient : ingredients) {
            var name = ingredient.name().trim().toLowerCase(Locale.ROOT);
            if (!seenNames.add(name)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate ingredient: " + name);
            }
            normalized.add(
                new IngredientEmbeddable(name, ingredient.vegetarian(), ingredient.quantity(), ingredient.unit())
            );
        }
        return normalized;
    }
}
