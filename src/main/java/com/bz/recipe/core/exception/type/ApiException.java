package com.bz.recipe.core.exception.type;

import org.springframework.http.HttpStatus;

/**
 * Base for domain exceptions. GlobalExceptionHandler maps any subclass to an
 * RFC 7807 response, so new exception types need no handler of their own.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String title;

    protected ApiException(
        HttpStatus status,
        String title,
        String message
    ) {
        super(message);
        this.status = status;
        this.title = title;
    }

    public HttpStatus status() {
        return status;
    }

    public String title() {
        return title;
    }
}
