package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static com.bz.recipe.it.support.TestRequests.givenUser;
import static com.bz.recipe.it.support.TestUsers.OWNER_USER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.http.ContentType;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CreateRecipeIT extends BaseIntegrationTest {

    @Test
    void createRecipe_persistsRecipe() {
        var body = recipeBody("Recipe A", 5, List.of(ingredient("  INGREDIENT-A  ", true)));

        var created = givenUser(OWNER_USER)
            .contentType(ContentType.JSON)
            .body(body)
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", equalTo("Recipe A"))
            .body("instructions", equalTo("Step one. Step two."))
            .body("servings", equalTo(5))
            .body("createdBy", equalTo(OWNER_USER))
            .body("vegetarian", equalTo(true))
            .body("ingredients.size()", equalTo(1))
            .body("ingredients[0].name", equalTo("ingredient-a"))
            .body("ingredients[0].vegetarian", equalTo(true))
            .body("ingredients[0].quantity", equalTo(100))
            .body("ingredients[0].unit", equalTo("g"))
            .body("createdAt", notNullValue())
            .body("updatedAt", notNullValue())
            .extract();

        assertThat(created.header("Location")).isEqualTo("/api/v1/recipes/" + created.path("id"));
    }

    @Test
    void createRecipe_withDuplicateIngredientName_returns400() {
        var body = recipeBody(
            "Recipe B",
            2,
            List.of(ingredient("ingredient-a", true), ingredient("  INGREDIENT-A  ", true))
        );

        givenUser(OWNER_USER)
            .contentType(ContentType.JSON)
            .body(body)
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(400);
    }

    @Test
    void createRecipe_withInvalidBody_returns400WithFieldErrors() {
        var invalidBody = Map.of("name", "", "instructions", "", "servings", 0, "ingredients", List.of());

        givenUser(OWNER_USER).contentType(ContentType.JSON)
            .body(invalidBody)
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(400)
            .body("title", equalTo("Validation failed"))
            .body("errors.name", containsString("size must be between 1 and 255"))
            .body("errors.instructions", containsString("size must be between 1 and 10000"))
            .body("errors.servings", equalTo("must be greater than or equal to 1"))
            .body("errors.ingredients", equalTo("size must be between 1 and 100"));
    }
}
