package com.bz.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bz.recipe.core.exception.type.DuplicateIngredientException;
import com.bz.recipe.core.exception.type.ForbiddenException;
import com.bz.recipe.core.security.CurrentUser;
import com.bz.recipe.repository.RecipeRepository;
import com.bz.recipe.repository.entity.IngredientEmbeddable;
import com.bz.recipe.repository.entity.RecipeEntity;
import com.bz.recipe.service.domain.RecipeDetails;
import com.bz.recipe.service.domain.RecipeIngredient;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Covers what the service decides on its own: normalization, duplicate names and the ownership check, and
 * that a rejected call writes nothing. The paths through the API are covered by the integration tests.
 */
@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    private static final UUID USER_A = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1");
    private static final UUID USER_B = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2");

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private CurrentUser currentUser;

    @Spy
    private RecipeEntityMapper entityMapper = Mappers.getMapper(RecipeEntityMapper.class);

    @InjectMocks
    private RecipeService recipeService;

    private static RecipeIngredient ingredient(
        String name,
        boolean vegetarian
    ) {
        return new RecipeIngredient(name, vegetarian, 1, "pc");
    }

    @Test
    void create_normalizesIngredientNames_trimmedAndLowercased() {
        when(currentUser.id()).thenReturn(USER_A);
        when(recipeRepository.saveAndFlush(any(RecipeEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        var created = recipeService.create(sampleDetails("Recipe B", 2, List.of(ingredient("  INGREDIENT-A ", false))));

        assertThat(created.ingredients()).containsExactly(new RecipeIngredient("ingredient-a", false, 1, "pc"));
        assertThat(created.vegetarian()).isFalse();
    }

    @Test
    void create_withDuplicateIngredientName_throws_andStoresNothing() {
        var details = sampleDetails(
            "Recipe C",
            2,
            List.of(ingredient("ingredient-a", true), ingredient(" INGREDIENT-A ", true))
        );

        assertThatThrownBy(() -> recipeService.create(details))
            .isInstanceOf(DuplicateIngredientException.class)
            .hasMessageContaining("ingredient-a");

        verify(recipeRepository, never()).saveAndFlush(any());
    }

    @Test
    void update_byAnotherUser_throwsForbidden() {
        var entity = sampleEntity();
        when(currentUser.id()).thenReturn(USER_B);
        when(currentUser.isAdmin()).thenReturn(false);
        when(recipeRepository.findById(entity.getId())).thenReturn(Optional.of(entity));
        var details = sampleDetails("Recipe A Forbidden", 2, List.of(ingredient("ingredient-a", true)));

        assertThatThrownBy(() -> recipeService.update(entity.getId(), details))
            .isInstanceOf(ForbiddenException.class);

        verify(recipeRepository, never()).saveAndFlush(any());
    }

    @Test
    void delete_byAnotherUser_throws_andDeletesNothing() {
        var entity = sampleEntity();
        when(currentUser.id()).thenReturn(USER_B);
        when(currentUser.isAdmin()).thenReturn(false);
        when(recipeRepository.findById(entity.getId())).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> recipeService.delete(entity.getId())).isInstanceOf(ForbiddenException.class);

        verify(recipeRepository, never()).delete(any(RecipeEntity.class));
    }

    private static RecipeDetails sampleDetails(
        String name,
        int servings,
        List<RecipeIngredient> ingredients
    ) {
        return new RecipeDetails(name, "Step one. Step two.", servings, ingredients);
    }

    private static RecipeEntity sampleEntity() {
        var entity = new RecipeEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("Recipe A");
        entity.setInstructions("Step one. Step two.");
        entity.setServings(4);
        entity.setCreatedBy(USER_A);
        entity.getIngredients()
            .addAll(
                List.of(
                    new IngredientEmbeddable("ingredient-a", true, 1, "pc"),
                    new IngredientEmbeddable("ingredient-b", true, 1, "pc")
                )
            );
        return entity;
    }
}
