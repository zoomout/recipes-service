package com.bz.recipe.controller;

import com.bz.recipe.controller.mapper.RecipeDtoMapper;
import com.bz.recipe.core.api.RecipesApi;
import com.bz.recipe.core.dto.RecipePage;
import com.bz.recipe.core.dto.RecipeRequest;
import com.bz.recipe.core.dto.RecipeResponse;
import com.bz.recipe.service.RecipeService;
import com.bz.recipe.service.domain.RecipeFilter;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequiredArgsConstructor
public class RecipeController implements RecipesApi {

    private final RecipeService recipeService;
    private final RecipeDtoMapper mapper;

    @Override
    public ResponseEntity<RecipeResponse> createRecipe(
        RecipeRequest recipeRequest
    ) {
        var recipe = recipeService.create(mapper.toDomain(recipeRequest));
        var location = UriComponentsBuilder.fromPath(RecipesApi.PATH_GET_RECIPE).buildAndExpand(recipe.id()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(recipe));
    }

    @Override
    public ResponseEntity<RecipeResponse> getRecipe(
        UUID id
    ) {
        return ResponseEntity.ok(mapper.toResponse(recipeService.get(id)));
    }

    @Override
    public ResponseEntity<RecipePage> getRecipes(
        Boolean vegetarian,
        Integer servings,
        List<String> excludeIngredients,
        List<String> includeIngredients,
        String instructionsContain,
        Pageable pageable
    ) {
        var filter = new RecipeFilter(
            vegetarian,
            servings,
            includeIngredients,
            excludeIngredients,
            instructionsContain
        );
        return ResponseEntity.ok(mapper.toPage(recipeService.getRecipes(filter, pageable)));
    }

    @Override
    public ResponseEntity<RecipeResponse> updateRecipe(
        UUID id,
        RecipeRequest request
    ) {
        var updated = recipeService.update(id, mapper.toDomain(request));
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @Override
    public ResponseEntity<Void> deleteRecipe(
        UUID id
    ) {
        recipeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
