package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static com.bz.recipe.it.support.TestIdentityProvider.audience;
import static com.bz.recipe.it.support.TestIdentityProvider.bearerTokenWith;
import static com.bz.recipe.it.support.TestRequests.givenReader;
import static com.bz.recipe.it.support.TestUsers.READER_USER;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.http.ContentType;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ErrorHandlingIT extends BaseIntegrationTest {

    @Test
    void getRecipe_withInvalidUuid_returns400() {
        givenReader().when().get("/api/v1/recipes/not-a-uuid").then().statusCode(400);
    }

    @Test
    void unsupportedMethod_returns405() {
        givenReader().when().patch("/api/v1/recipes/" + UUID.randomUUID()).then().statusCode(405);
    }

    @Test
    void unsupportedContentType_returns415() {
        givenReader()
            .contentType(ContentType.TEXT)
            .body("not json")
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(415);
    }

    @Test
    void createRecipe_withMalformedJson_returns400() {
        givenReader()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Unclosed")
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(400)
            .body("title", equalTo("Malformed request body"))
            .body("detail", equalTo("Request body is not readable or contains an invalid value"));
    }

    @Test
    void createRecipe_withNonAsciiName_returns400WithFieldError() {
        givenReader()
            .contentType(ContentType.JSON)
            .body(recipeBody("Récipe", 2, List.of(ingredient("ingredient-a", true))))
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(400)
            .body("title", equalTo("Validation failed"))
            .body("detail", equalTo("Request body validation failed"))
            .body("errors.name", equalTo("must match \"^[ -~]+$\""));
    }

    @Test
    void getRecipes_withServingsBelowMinimum_returns400WithParameterError() {
        givenReader()
            .when()
            .get("/api/v1/recipes?servings=0")
            .then()
            .statusCode(400)
            .body("title", equalTo("Validation failed"))
            .body("detail", equalTo("Request validation failed"))
            .body("errors.servings", equalTo("must be greater than or equal to 1"));
    }

    @Test
    void request_withoutToken_returns401() {
        given()
            .contentType(ContentType.JSON)
            .body(recipeBody("Recipe B", 2, List.of(ingredient("ingredient-a", true))))
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(401);
    }

    @Test
    void request_withTokenFromAnotherIssuer_returns401() {
        var token = bearerTokenWith("https://evil.example.com", audience(), READER_USER);

        given().header("Authorization", "Bearer " + token).when().get("/api/v1/recipes").then().statusCode(401);
    }

    @Test
    void getRecipes_withUnknownSortProperty_returns400() {
        givenReader()
            .when()
            .get("/api/v1/recipes?sort=nonexistent")
            .then()
            .statusCode(400)
            .body("title", equalTo("Invalid sort property"));
    }
}
