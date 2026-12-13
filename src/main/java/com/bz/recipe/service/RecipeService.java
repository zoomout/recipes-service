package com.bz.recipe.service;

import com.bz.recipe.repository.RecipeRepository;
import com.bz.recipe.repository.entity.IngredientEmbeddable;
import com.bz.recipe.repository.entity.RecipeEntity;
import com.bz.recipe.service.domain.Recipe;
import com.bz.recipe.service.domain.RecipeDetails;
import com.bz.recipe.service.domain.RecipeFilter;
import com.bz.recipe.service.domain.RecipeIngredient;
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
        var recipe = find(id);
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

    @Transactional
    public void delete(
        UUID id
    ) {
        recipeRepository.findById(id).ifPresent(recipe -> {
            recipeRepository.delete(recipe);
            log.info("Recipe {} deleted", id);
        });
    }

    @Transactional
    public Recipe update(
        UUID id,
        RecipeDetails details
    ) {
        var recipe = find(id);
        applyDetails(recipe, details);
        var saved = recipeRepository.saveAndFlush(recipe);
        log.info("Recipe {} updated", id);
        return entityMapper.toDomain(saved);
    }

    private RecipeEntity find(
        UUID id
    ) {
        return recipeRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found: " + id));
    }

    private static void applyDetails(
        RecipeEntity recipe,
        RecipeDetails details
    ) {
        var ingredients = normalize(details.ingredients());
        recipe.setName(details.name());
        recipe.setInstructions(details.instructions());
        recipe.setServings(details.servings());
        recipe.getIngredients().clear();
        recipe.getIngredients().addAll(ingredients);
    }

    private static List<IngredientEmbeddable> normalize(
        List<RecipeIngredient> ingredients
    ) {
        var normalized = ingredients.stream().map(RecipeService::normalize).toList();
        requireUniqueNames(normalized);
        return normalized;
    }

    private static IngredientEmbeddable normalize(
        RecipeIngredient ingredient
    ) {
        return new IngredientEmbeddable(
            ingredient.name().trim().toLowerCase(Locale.ROOT),
            ingredient.vegetarian(),
            ingredient.quantity(),
            ingredient.unit()
        );
    }

    private static void requireUniqueNames(
        List<IngredientEmbeddable> ingredients
    ) {
        var seenNames = new HashSet<String>();
        for (var ingredient : ingredients) {
            if (!seenNames.add(ingredient.name())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate ingredient: " + ingredient.name());
            }
        }
    }
}
