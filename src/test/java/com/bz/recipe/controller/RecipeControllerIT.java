package com.bz.recipe.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.bz.recipe.core.dto.Ingredient;
import com.bz.recipe.core.dto.RecipeRequest;
import com.bz.recipe.core.dto.RecipeResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class RecipeControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsAndReadsRecipe() throws Exception {
        var tester = MockMvcTester.create(mockMvc);
        var request = new RecipeRequest(
            "Pancakes",
            "Mix the ingredients and bake in the oven.",
            4,
            List.of(new Ingredient("flour", true, 200, Ingredient.UnitEnum.G))
        );

        var createResult = tester.post()
            .uri("/api/v1/recipes")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .exchange();

        assertThat(createResult).hasStatusOk();
        var created = readRecipe(createResult.getResponse().getContentAsString());

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Pancakes");
        assertThat(created.getInstructions()).isEqualTo("Mix the ingredients and bake in the oven.");
        assertThat(created.getServings()).isEqualTo(4);
        assertThat(created.getCreatedAt()).isNotNull();
        assertThat(created.getUpdatedAt()).isNotNull();

        var getResult = tester.get()
            .uri("/api/v1/recipes/{id}", created.getId())
            .exchange();

        assertThat(getResult).hasStatusOk();
        var found = readRecipe(getResult.getResponse().getContentAsString());

        assertThat(found.getId()).isEqualTo(created.getId());
        assertThat(found.getName()).isEqualTo("Pancakes");
        assertThat(found.getInstructions()).isEqualTo("Mix the ingredients and bake in the oven.");
        assertThat(found.getServings()).isEqualTo(4);
    }

    private RecipeResponse readRecipe(
        String body
    ) {
        return objectMapper.readValue(body, RecipeResponse.class);
    }
}
