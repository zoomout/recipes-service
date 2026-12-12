package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreateRecipeIT extends BaseIntegrationTest {

    @Test
    void createRecipe_persistsRecipe() {
        var body = recipeBody("Recipe A", 5, List.of(ingredient("ingredient-a", true)));

        RestAssured.given()
            .contentType(ContentType.JSON)
            .body(body)
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(200)
            .body("id", notNullValue())
            .body("name", equalTo("Recipe A"))
            .body("instructions", equalTo("Step one. Step two."))
            .body("servings", equalTo(5))
            .body("createdAt", notNullValue())
            .body("updatedAt", notNullValue());
    }
}
