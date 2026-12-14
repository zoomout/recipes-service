package com.bz.recipe.it;

import static com.bz.recipe.it.support.RecipeBodies.ingredient;
import static com.bz.recipe.it.support.RecipeBodies.recipeBody;
import static com.bz.recipe.it.support.TestIngredient.veg;
import static com.bz.recipe.it.support.TestRequests.givenReader;
import static com.bz.recipe.it.support.TestRequests.givenUser;
import static com.bz.recipe.it.support.TestUsers.OWNER_USER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.http.ContentType;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Map;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class GetRecipesFilterIT extends BaseIntegrationTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void seedRecipes() {
        create(recipeBody("Veggie bake", 4, List.of(ingredient("flour", true), ingredient("tomato", true))));
        create(recipeBody("Meat stew", 4, List.of(ingredient("beef", false), ingredient("tomato", true))));
        create(recipeBody("Flat bread", 2, List.of(ingredient("flour", true))));
    }

    @Test
    void filterByVegetarian() {
        search("vegetarian=true").body("content.name", containsInAnyOrder("Veggie bake", "Flat bread"));
        search("vegetarian=false").body("content.name", contains("Meat stew"));
    }

    @Test
    void filterByIncludeIngredients_matchesRecipesWithAllOfThem() {
        search("includeIngredients=flour").body("content.name", containsInAnyOrder("Veggie bake", "Flat bread"));
        search("includeIngredients=flour&includeIngredients=tomato").body("content.name", contains("Veggie bake"));
    }

    @Test
    void filterByExcludeIngredients_matchesRecipesWithNoneOfThem() {
        search("excludeIngredients=beef").body("content.name", containsInAnyOrder("Veggie bake", "Flat bread"));
        search("excludeIngredients=beef&excludeIngredients=tomato").body("content.name", contains("Flat bread"));
    }

    @Test
    void filterByInstructions() {
        search("instructionsContain=STEP ONE").body(
            "content.name",
            containsInAnyOrder("Veggie bake", "Meat stew", "Flat bread")
        );
        search("instructionsContain=grill").body("content.name", empty());
    }

    @Test
    void pagination_returnsOnePageAtATimeAndSaysIfMoreExist() {
        search("size=2&sort=name,asc").body("content.name", contains("Flat bread", "Meat stew"))
            .body("page.size", equalTo(2))
            .body("page.number", equalTo(0))
            .body("page.hasNext", equalTo(true));

        search("size=2&page=1&sort=name,asc").body("content.name", contains("Veggie bake"))
            .body("page.number", equalTo(1))
            .body("page.hasNext", equalTo(false));
    }

    @Test
    void sortByUnknownProperty_returns400() {
        givenReader().when().get("/api/v1/recipes?sort=secret,asc").then().statusCode(400);
    }

    @Test
    void filtersCombine() {
        search("vegetarian=true&servings=4&includeIngredients=tomato").body("content.name", contains("Veggie bake"));
        search("servings=4&excludeIngredients=beef").body("content.name", contains("Veggie bake"));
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
            .statusCode(201);
    }

    @Test
    void filterByInstructions_matchesWildcardCharactersLiterally() {
        fixtures.insertRecipe("Percent", 4, "Reduce to 100% done.", OWNER_USER, List.of(veg("sugar")));

        givenReader().queryParam("instructionsContain", "100% done")
            .when()
            .get("/api/v1/recipes")
            .then()
            .statusCode(200)
            .body("content.name", contains("Percent"));

        givenReader().queryParam("instructionsContain", "100_")
            .when()
            .get("/api/v1/recipes")
            .then()
            .statusCode(200)
            .body("content.name", empty());
    }

    @Test
    void firstPageIsFull() {
        search("page=0&size=2&sort=name,asc").body("content.size()", equalTo(2))
            .body("page.size", equalTo(2))
            .body("page.number", equalTo(0))
            .body("page.hasNext", equalTo(true));
    }

    @Test
    void pageLoad_doesNotRunOneQueryPerRecipe() {
        for (int i = 0; i < 10; i++) {
            fixtures.insertRecipe("Bulk " + i, 4, OWNER_USER, List.of(veg("flour"), veg("extra-" + i)));
        }
        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        search("size=100").body("content.size()", equalTo(13));

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
        statistics.setStatisticsEnabled(false);
    }
}
