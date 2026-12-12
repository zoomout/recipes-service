package com.bz.recipe.controller;

import com.bz.recipe.core.api.DefaultApi;
import com.bz.recipe.core.dto.RecipeRequest;
import com.bz.recipe.core.dto.RecipeResponse;
import com.bz.recipe.service.RecipeService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RecipeController implements DefaultApi {

    private final RecipeService recipeService;

    @Override
    public ResponseEntity<RecipeResponse> createRecipe(
        RecipeRequest recipeRequest
    ) {
        return ResponseEntity.ok(recipeService.create(recipeRequest));
    }

    @Override
    public ResponseEntity<RecipeResponse> getRecipe(
        UUID id
    ) {
        return ResponseEntity.ok(recipeService.get(id));
    }

    @Override
    public ResponseEntity<List<RecipeResponse>> getRecipes(
        Boolean vegetarian,
        Integer servings,
        List<String> ingredients,
        String instructionsContain
    ) {
        return ResponseEntity.ok(recipeService.getRecipes(vegetarian, servings, ingredients, instructionsContain));
    }

    @Override
    public ResponseEntity<RecipeResponse> updateRecipe(
        UUID id,
        RecipeRequest recipeRequest
    ) {
        return ResponseEntity.ok(recipeService.update(id, recipeRequest));
    }

    @Override
    public ResponseEntity<Void> deleteRecipe(
        UUID id
    ) {
        recipeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
