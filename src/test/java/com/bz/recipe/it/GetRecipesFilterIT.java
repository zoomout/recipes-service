package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static com.bz.recipe.it.support.TestRequests.givenReader;
import static com.bz.recipe.it.support.TestRequests.givenUser;
import static com.bz.recipe.it.support.TestUsers.OWNER_USER;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.containsInAnyOrder;

import io.restassured.http.ContentType;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GetRecipesFilterIT extends BaseIntegrationTest {

    @BeforeEach
    void seedRecipes() {
        create(recipeBody("Veggie bake", 4, List.of(ingredient("flour", true), ingredient("tomato", true))));
        create(recipeBody("Meat stew", 4, List.of(ingredient("beef", false), ingredient("tomato", true))));
        create(recipeBody("Flat bread", 2, List.of(ingredient("flour", true))));
    }

    @Test
    void filterByVegetarian() {
        search("vegetarian=true").body("name", containsInAnyOrder("Veggie bake", "Flat bread"));
        search("vegetarian=false").body("name", contains("Meat stew"));
    }

    @Test
    void filterByServings() {
        search("servings=2").body("name", contains("Flat bread"));
    }

    @Test
    void filterByIncludeIngredients_matchesRecipesWithAllOfThem() {
        search("includeIngredients=flour").body("name", containsInAnyOrder("Veggie bake", "Flat bread"));
        search("includeIngredients=flour&includeIngredients=tomato").body("name", contains("Veggie bake"));
    }

    @Test
    void filterByExcludeIngredients_matchesRecipesWithNoneOfThem() {
        search("excludeIngredients=beef").body("name", containsInAnyOrder("Veggie bake", "Flat bread"));
        search("excludeIngredients=beef&excludeIngredients=tomato").body("name", contains("Flat bread"));
    }

    @Test
    void filterByIngredients_isCaseInsensitive() {
        search("includeIngredients=FLOUR").body("name", containsInAnyOrder("Veggie bake", "Flat bread"));
        search("excludeIngredients=BEEF").body("name", containsInAnyOrder("Veggie bake", "Flat bread"));
    }

    @Test
    void filterByInstructions() {
        search("instructionsContain=STEP ONE").body("name", containsInAnyOrder("Veggie bake", "Meat stew", "Flat bread"));
        search("instructionsContain=grill").body("name", empty());
    }

    @Test
    void filtersCombine() {
        search("vegetarian=true&servings=4&includeIngredients=tomato").body("name", contains("Veggie bake"));
        search("servings=4&excludeIngredients=beef").body("name", contains("Veggie bake"));
    }

    private static io.restassured.response.ValidatableResponse search(
        String query
    ) {
        return givenReader().when().get("/api/v1/recipes?" + query).then().statusCode(200);
    }

    private static void create(
        Map<String, Object> body
    ) {
        givenUser(OWNER_USER)
            .contentType(ContentType.JSON)
            .body(body)
            .when()
            .post("/api/v1/recipes")
            .then()
            .statusCode(200);
    }
}
