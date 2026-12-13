package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DeleteRecipeIT extends BaseIntegrationTest {

    @Test
    void deleteRecipe_removesRecipe() {
        var id = RestAssured.given()
            .contentType(ContentType.JSON)
            .body(recipeBody("Recipe C", 3, List.of(ingredient("ingredient-c", true))))
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(200)
            .extract()
            .path("id")
            .toString();

        RestAssured.given().when().delete("/api/v1/recipes/" + id).then().statusCode(204);
        RestAssured.given().when().get("/api/v1/recipes/" + id).then().statusCode(404);
    }

    @Test
    void deleteRecipe_whenAbsent_returns204() {
        RestAssured.given().when().delete("/api/v1/recipes/" + UUID.randomUUID()).then().statusCode(204);
    }
}
