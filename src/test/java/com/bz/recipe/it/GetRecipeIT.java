package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static com.bz.recipe.it.support.TestRequests.givenReader;
import static com.bz.recipe.it.support.TestRequests.givenUser;
import static com.bz.recipe.it.support.TestUsers.OWNER_USER;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GetRecipeIT extends BaseIntegrationTest {

    @Test
    void getRecipe_returnsPersistedRecipe() {
        var id = givenUser(OWNER_USER)
            .contentType(ContentType.JSON)
            .body(
                recipeBody("Recipe A", 3, List.of(ingredient("ingredient-a", true), ingredient("ingredient-b", true)))
            )
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(201)
            .extract()
            .path("id")
            .toString();

        givenReader()
            .when()
            .get("/api/v1/recipes/" + id)
            .then()
            .statusCode(200)
            .body("id", equalTo(id))
            .body("name", equalTo("Recipe A"))
            .body("vegetarian", equalTo(true))
            .body("servings", equalTo(3))
            .body("ingredients.name", contains("ingredient-a", "ingredient-b"))
            .body("createdBy", equalTo(OWNER_USER));
    }

    @Test
    void getRecipe_whenAbsent_returns404() {
        givenReader().when().get("/api/v1/recipes/" + UUID.randomUUID()).then().statusCode(404);
    }

    @Test
    void getRecipe_withoutToken_returns401() {
        RestAssured.given().when().get("/api/v1/recipes/" + UUID.randomUUID()).then().statusCode(401);
    }

}
