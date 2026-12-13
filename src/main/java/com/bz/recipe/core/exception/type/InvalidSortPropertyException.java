package com.bz.recipe.core.exception.type;

import java.util.Collection;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;

public class InvalidSortPropertyException extends ApiException {

    public InvalidSortPropertyException(
        String property,
        Collection<String> allowed
    ) {
        super(
            HttpStatus.BAD_REQUEST, "Invalid sort property", "Invalid sort property: " + property + "; allowed: " + allowed
                .stream()
                .sorted()
                .collect(Collectors.joining(", "))
        );
    }
}
