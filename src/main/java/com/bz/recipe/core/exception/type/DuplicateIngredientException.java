package com.bz.recipe.core.exception.type;

import org.springframework.http.HttpStatus;

public class DuplicateIngredientException extends ApiException {

    public DuplicateIngredientException(
        String name
    ) {
        super(
            HttpStatus.BAD_REQUEST, "Duplicate ingredient", "Duplicate ingredient '" + name + "': ingredient names must be unique within a recipe"
        );
    }
}
