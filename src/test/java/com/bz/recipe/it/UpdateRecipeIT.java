package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static com.bz.recipe.it.support.TestRequests.givenUser;
import static com.bz.recipe.it.support.TestUsers.ANOTHER_USER;
import static com.bz.recipe.it.support.TestUsers.OWNER_USER;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.http.ContentType;
import java.util.List;
import org.junit.jupiter.api.Test;

class UpdateRecipeIT extends BaseIntegrationTest {

    @Test
    void updateRecipe_replacesDetails() {
        var id = createRecipe();

        givenUser(OWNER_USER)
            .contentType(ContentType.JSON)
            .body(recipeBody("Recipe A2", 6, List.of(ingredient("ingredient-b", false))))
            .when()
            .put("/api/v1/recipes/" + id)
            .then()
            .statusCode(200)
            .body("name", equalTo("Recipe A2"))
            .body("servings", equalTo(6))
            .body("vegetarian", equalTo(false))
            .body("ingredients.size()", equalTo(1))
            .body("ingredients[0].name", equalTo("ingredient-b"));
    }

    @Test
    void updateRecipe_byAnotherUser_returns403() {
        var id = createRecipe();

        givenUser(ANOTHER_USER)
            .contentType(ContentType.JSON)
            .body(recipeBody("Recipe A4", 6, List.of(ingredient("ingredient-b", true))))
            .when()
            .put("/api/v1/recipes/" + id)
            .then()
            .statusCode(403);
    }

    private static String createRecipe() {
        return givenUser(OWNER_USER)
            .contentType(ContentType.JSON)
            .body(recipeBody("Recipe A", 5, List.of(ingredient("ingredient-A", true))))
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(200)
            .extract()
            .path("id");
    }
}
