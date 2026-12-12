package com.bz.recipe.service;

import com.bz.recipe.core.dto.RecipeRequest;
import com.bz.recipe.core.dto.RecipeResponse;
import com.bz.recipe.repository.RecipeRepository;
import com.bz.recipe.repository.entity.RecipeEntity;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecipeService {

    private final RecipeRepository recipeRepository;

    public RecipeResponse create(
        RecipeRequest request
    ) {
        var recipe = new RecipeEntity();
        recipe.setName(request.getName());
        recipe.setInstructions(request.getInstructions());
        recipe.setServings(request.getServings());
        var saved = recipeRepository.saveAndFlush(recipe);
        log.info("Recipe {} created", saved.getId());
        return toResponse(saved);
    }

    public RecipeResponse get(
        UUID id
    ) {
        var recipe = recipeRepository.findById(id).orElseThrow();
        log.info("Recipe {} read", id);
        return toResponse(recipe);
    }

    // TODO impl
    public List<RecipeResponse> getRecipes(
        Boolean vegetarian,
        Integer servings,
        List<String> ingredients,
        String instructionsContain
    ) {
        log.info(
            "Recipe search with vegetarian {}, servings {}, ingredients {}, instructions {}",
            vegetarian,
            servings,
            ingredients,
            instructionsContain
        );
        throw new UnsupportedOperationException("TODO");
    }

    //TODO
    public void delete(
        UUID id
    ) {
        log.info("Recipe {} deleted", id);
        throw new UnsupportedOperationException("TODO");
    }

    // TODO
    public RecipeResponse update(
        UUID id,
        RecipeRequest request
    ) {
        log.info("Recipe {} updated", id);
        throw new UnsupportedOperationException("TODO");
    }

    private static RecipeResponse toResponse(
        RecipeEntity recipe
    ) {
        return new RecipeResponse()
            .id(recipe.getId())
            .name(recipe.getName())
            .instructions(recipe.getInstructions())
            .servings(recipe.getServings())
            .createdAt(recipe.getCreatedAt())
            .updatedAt(recipe.getUpdatedAt());
    }
}
