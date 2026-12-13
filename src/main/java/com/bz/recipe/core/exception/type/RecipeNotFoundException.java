package com.bz.recipe.core.exception.type;

import java.util.UUID;
import org.springframework.http.HttpStatus;

public class RecipeNotFoundException extends ApiException {

    public RecipeNotFoundException(
        UUID id
    ) {
        super(HttpStatus.NOT_FOUND, "Recipe not found", "Recipe not found: " + id);
    }
}
