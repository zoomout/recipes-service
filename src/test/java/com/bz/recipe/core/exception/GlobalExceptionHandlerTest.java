package com.bz.recipe.core.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void unexpectedException_returns500_withoutLeakingTheCause() {
        var problem = handler.handleUnexpected(new IllegalStateException("connection pool exhausted"));

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problem.getTitle()).isEqualTo("Internal server error");
        assertThat(problem.getDetail()).isEqualTo("An unexpected error occurred");
    }

    @Test
    void parameterViolation_withSeveralMessagesOnOneField_joinsThem() {
        var problem = handler.handleConstraintViolation(
            new ConstraintViolationException(
                Set.of(
                    violation(
                        path("getRecipes.servings", node(ElementKind.PARAMETER, "servings")),
                        "must be at least 1"
                    ),
                    violation(path("getRecipes.servings", node(ElementKind.PARAMETER, "servings")), "must not be null")
                )
            )
        );

        assertThat(errors(problem).get("servings").split("; "))
            .containsExactlyInAnyOrder("must be at least 1", "must not be null");
    }

    @Test
    void violationWithoutParameterNode_fallsBackToTheFullPath() {
        var problem = handler.handleConstraintViolation(
            new ConstraintViolationException(
                Set.of(violation(path("checkRecipe", node(ElementKind.METHOD, "checkRecipe")), "invalid combination"))
            )
        );

        assertThat(errors(problem)).containsEntry("checkRecipe", "invalid combination");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> errors(
        ProblemDetail problem
    ) {
        var properties = problem.getProperties();
        assertThat(properties).isNotNull();
        return (Map<String, String>) properties.get("errors");
    }

    private static ConstraintViolation<Object> violation(
        Path propertyPath,
        String message
    ) {
        ConstraintViolation<Object> violation = mock();
        when(violation.getPropertyPath()).thenReturn(propertyPath);
        when(violation.getMessage()).thenReturn(message);
        return violation;
    }

    private static Path path(
        String rendered,
        Path.Node... nodes
    ) {
        return new Path() {
            @Override
            public Iterator<Path.Node> iterator() {
                return List.of(nodes).iterator();
            }

            @Override
            public String toString() {
                return rendered;
            }
        };
    }

    private static Path.Node node(
        ElementKind kind,
        String name
    ) {
        var node = mock(Path.Node.class);
        when(node.getKind()).thenReturn(kind);
        when(node.getName()).thenReturn(name);
        return node;
    }

}
