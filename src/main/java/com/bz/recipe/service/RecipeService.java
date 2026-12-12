package com.bz.recipe.service;

import com.bz.recipe.core.dto.RecipeRequest;
import com.bz.recipe.core.dto.RecipeResponse;
import com.bz.recipe.core.dto.RecipeUpdateRequest;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RecipeService {
    //TODO
    public RecipeResponse create(
        RecipeRequest request
    ) {
        log.info("Recipe {} created", request.getName());
        throw new UnsupportedOperationException("TODO");
    }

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

    public void delete(
        UUID id
    ) {
        log.info("Recipe {} deleted", id);
        throw new UnsupportedOperationException("TODO");
    }

    public RecipeResponse get(
        UUID id
    ) {
        log.info("Recipe {} read", id);
        throw new UnsupportedOperationException("TODO");
    }

    public RecipeResponse update(
        UUID id,
        RecipeUpdateRequest request
    ) {
        log.info("Recipe {} updated", id);
        throw new UnsupportedOperationException("TODO");
    }
}
