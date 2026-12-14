package com.bz.recipe.core.exception;

import com.bz.recipe.core.exception.type.ApiException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import java.util.StringJoiner;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final BinaryOperator<String> JOIN_MESSAGES = (a, b) -> a + "; " + b;

    @ExceptionHandler(ApiException.class)
    ProblemDetail handleApi(
        ApiException ex
    ) {
        if (ex.status() == HttpStatus.FORBIDDEN) {
            log.warn("Forbidden: {}", ex.getMessage());
        } else {
            log.debug("{}: {}", ex.title(), ex.getMessage());
        }
        var problem = ProblemDetail.forStatus(ex.status());
        problem.setTitle(ex.title());
        problem.setDetail(ex.getMessage());
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        log.debug("Request body validation failed: {}", ex.getMessage());
        var problem = validationProblem("Request body validation failed");
        var errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(FieldError::getField, fe -> orInvalid(fe.getDefaultMessage()), JOIN_MESSAGES));
        problem.setProperty("errors", errors);
        return new ResponseEntity<>(problem, headers, status);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
        HttpMessageNotReadableException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        log.debug("Unreadable request body: {}", ex.getMessage());
        var problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Malformed request body");
        problem.setDetail("Request body is not readable or contains an invalid value");
        return new ResponseEntity<>(problem, headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolation(
        ConstraintViolationException ex
    ) {
        log.debug("Request validation failed: {}", ex.getMessage());
        var problem = validationProblem("Request validation failed");
        var errors = ex.getConstraintViolations()
            .stream()
            .collect(
                Collectors.toMap(
                    violation -> fieldName(violation.getPropertyPath()),
                    violation -> orInvalid(
                        violation
                            .getMessage()
                    ),
                    JOIN_MESSAGES
                )
            );
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(
        Exception ex
    ) {
        log.error("Unexpected error", ex);
        var problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        problem.setTitle("Internal server error");
        problem.setDetail("An unexpected error occurred");
        return problem;
    }

    private static ProblemDetail validationProblem(
        String detail
    ) {
        var problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Validation failed");
        problem.setDetail(detail);
        return problem;
    }

    /**
     * Return only parameter and property, removing full path to property
     */
    private static String fieldName(
        Path propertyPath
    ) {
        var name = new StringJoiner(".");
        for (var node : propertyPath) {
            if (node.getKind() != ElementKind.METHOD) {
                name.add(node.getName());
            }
        }
        return name.length() == 0 ? String.valueOf(propertyPath) : name.toString();
    }

    private static String orInvalid(
        String message
    ) {
        return message == null ? "invalid" : message;
    }
}
