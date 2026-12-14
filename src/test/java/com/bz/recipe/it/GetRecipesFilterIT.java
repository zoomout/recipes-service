package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static com.bz.recipe.it.support.TestRequests.givenReader;
import static com.bz.recipe.it.support.TestRequests.givenUser;
import static com.bz.recipe.it.support.TestUsers.OWNER_USER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GetRecipesFilterIT extends BaseIntegrationTest {

    private static final String VEGGIE_BAKE = "Veggie bake";
    private static final String MEAT_STEW = "Meat stew";
    private static final String FLAT_BREAD = "Flat bread";

    @BeforeEach
    void seedRecipes() {
        create(recipeBody(VEGGIE_BAKE, 4, List.of(ingredient("flour", true), ingredient("tomato", true))));
        create(recipeBody(MEAT_STEW, 4, List.of(ingredient("beef", false), ingredient("tomato", true))));
        create(recipeBody(FLAT_BREAD, 2, List.of(ingredient("flour", true))));
    }

    @Test
    void filter_matchesRecipes() {
        assertThat(namesFrom(search("vegetarian=true"))).containsExactlyInAnyOrder(VEGGIE_BAKE, FLAT_BREAD);
        assertThat(namesFrom(search("includeIngredients=flour&includeIngredients=tomato")))
            .containsExactly(VEGGIE_BAKE);
        assertThat(namesFrom(search("excludeIngredients=beef&excludeIngredients=tomato"))).containsExactly(FLAT_BREAD);
        assertThat(namesFrom(search("instructionsContain=grill"))).isEmpty();
    }

    @Test
    void page_returnsOnePageAndSaysIfMoreExist() {
        var firstPage = search("size=2&sort=name,asc").body("page.size", equalTo(2))
            .body("page.number", equalTo(0))
            .body("page.hasNext", equalTo(true));
        assertThat(namesFrom(firstPage)).containsExactly(FLAT_BREAD, MEAT_STEW);

        var lastPage = search("size=2&page=1&sort=name,asc").body("page.number", equalTo(1))
            .body("page.hasNext", equalTo(false));
        assertThat(namesFrom(lastPage)).containsExactly(VEGGIE_BAKE);
    }

    @Test
    void sortByUnknownProperty_returns400() {
        givenReader().when().get("/api/v1/recipes?sort=secret,asc").then().statusCode(400);
    }

    private static List<String> namesFrom(
        ValidatableResponse response
    ) {
        return response.extract().path("content.name");
    }

    private static ValidatableResponse search(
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
            .statusCode(201);
    }
}
