package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static com.bz.recipe.it.support.TestIngredient.veg;
import static com.bz.recipe.it.support.TestRequests.givenAdmin;
import static com.bz.recipe.it.support.TestRequests.givenUser;
import static com.bz.recipe.it.support.TestUsers.ANOTHER_USER;
import static com.bz.recipe.it.support.TestUsers.OWNER_USER;
import static org.assertj.core.api.Assertions.assertThat;

import io.restassured.http.ContentType;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DeleteRecipeIT extends BaseIntegrationTest {

    @Test
    void deleteRecipe_removesRecipe() {
        var id = givenUser(OWNER_USER)
            .contentType(ContentType.JSON)
            .body(recipeBody("Recipe C", 3, List.of(ingredient("ingredient-c", true))))
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(201)
            .extract()
            .path("id")
            .toString();

        givenUser(OWNER_USER).when().delete("/api/v1/recipes/" + id).then().statusCode(204);
        givenUser(OWNER_USER).when().get("/api/v1/recipes/" + id).then().statusCode(404);
    }

    @Test
    void deleteRecipe_whenAbsent_returns204() {
        givenUser(OWNER_USER).when().delete("/api/v1/recipes/" + UUID.randomUUID()).then().statusCode(204);
    }

    @Test
    void deleteRecipe_byAdmin_removesAnyRecipe() {
        var id = fixtures.insertRecipe("Recipe B", 2, OWNER_USER, List.of(veg("ingredient-a")));

        givenAdmin().when().delete("/api/v1/recipes/" + id).then().statusCode(204);

        assertThat(fixtures.countRecipes(id)).isZero();
    }

    @Test
    void deleteRecipe_byAnotherUser_returns403_andDeletesNothing() {
        var id = fixtures.insertRecipe("Recipe C", 2, OWNER_USER, List.of(veg("ingredient-a")));

        givenUser(ANOTHER_USER).when().delete("/api/v1/recipes/" + id).then().statusCode(403);

        assertThat(fixtures.countRecipes(id)).isEqualTo(1);
    }
}
