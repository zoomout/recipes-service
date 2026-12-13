package com.bz.recipe.core.exception.type;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends ApiException {

    public ForbiddenException(
        String message
    ) {
        super(HttpStatus.FORBIDDEN, "Forbidden", message);
    }
}
