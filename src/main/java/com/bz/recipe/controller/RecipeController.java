package com.bz.recipe.controller;

import com.bz.recipe.core.api.DefaultApi;
import com.bz.recipe.core.dto.RecipeRequest;
import com.bz.recipe.core.dto.RecipeResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RecipeController implements DefaultApi {
    //TODO
    @Override
    public ResponseEntity<RecipeResponse> createRecipe(
        RecipeRequest recipeRequest
    ) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public ResponseEntity<RecipeResponse> getRecipe(
        UUID id
    ) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public ResponseEntity<List<RecipeResponse>> getRecipes(
        Boolean vegetarian,
        Integer servings,
        List<String> ingredients,
        String instructionsContain
    ) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public ResponseEntity<RecipeResponse> updateRecipe(
        UUID id,
        RecipeRequest recipeRequest
    ) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public ResponseEntity<Void> deleteRecipe(
        UUID id
    ) {
        throw new UnsupportedOperationException("TODO");
    }
}
