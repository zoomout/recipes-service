package com.bz.recipe.service;

import com.bz.recipe.core.security.CurrentUser;
import com.bz.recipe.repository.RecipeRepository;
import com.bz.recipe.repository.entity.IngredientEmbeddable;
import com.bz.recipe.repository.entity.RecipeEntity;
import com.bz.recipe.service.domain.Recipe;
import com.bz.recipe.service.domain.RecipeDetails;
import com.bz.recipe.service.domain.RecipeFilter;
import com.bz.recipe.service.domain.RecipeIngredient;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final RecipeEntityMapper entityMapper;
    private final CurrentUser currentUser;

    @Transactional
    public Recipe create(
        RecipeDetails details
    ) {
        var recipe = new RecipeEntity();
        applyDetails(recipe, details);
        recipe.setCreatedBy(currentUser.id());
        var saved = recipeRepository.saveAndFlush(recipe);
        log.info("Recipe {} created by {}", saved.getId(), currentUser.id());
        return entityMapper.toDomain(saved);
    }

    @Transactional(readOnly = true)
    public Recipe get(
        UUID id
    ) {
        var recipe = find(id);
        log.info("Recipe {} read", id);
        return entityMapper.toDomain(recipe);
    }

    @Transactional(readOnly = true)
    public Slice<Recipe> getRecipes(
        RecipeFilter filter,
        Pageable pageable
    ) {
        validatePageable(pageable);
        log.info("Recipe search with {} and {}", filter, pageable);
        var excluded = normalizeIngredientNames(filter.excludedIngredients());
        var included = normalizeIngredientNames(filter.includedIngredients());
        var slice = recipeRepository.search(
            filter.vegetarian(),
            filter.servings(),
            excluded,
            excluded.size(),
            included,
            included.size(),
            instructionsPattern(filter.instructionsText()),
            pageable
        );
        return slice.map(entityMapper::toDomain);
    }

    @Transactional
    public void delete(
        UUID id
    ) {
        recipeRepository.findById(id).ifPresent(recipe -> {
            requireOwnerOrAdmin(recipe);
            recipeRepository.delete(recipe);
            log.info("Recipe {} deleted by {}", id, currentUser.id());
        });
    }

    @Transactional
    public Recipe update(
        UUID id,
        RecipeDetails details
    ) {
        var recipe = find(id);
        requireOwnerOrAdmin(recipe);
        applyDetails(recipe, details);
        var saved = recipeRepository.saveAndFlush(recipe);
        log.info("Recipe {} updated by {}", id, currentUser.id());
        return entityMapper.toDomain(saved);
    }

    private void validatePageable(
        Pageable pageable
    ) {
        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot sort by %s, allowed properties are %s".formatted(order.getProperty(), ALLOWED_SORT_PROPERTIES)
                );
            }
        }
    }

    private RecipeEntity find(
        UUID id
    ) {
        return recipeRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found: " + id));
    }

    private void requireOwnerOrAdmin(
        RecipeEntity recipe
    ) {
        if (!currentUser.isAdmin() && !recipe.getCreatedBy().equals(currentUser.id())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only admin and creator can modify recipe: " + recipe.getId()
            );
        }
    }

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set
        .of("id", "name", "servings", "createdAt", "updatedAt");

    /**
     * Trim, drop blanks, lowercase and deduplicate
     */
    private static List<String> normalizeIngredientNames(
        List<String> strings
    ) {
        return Optional.ofNullable(strings)
            .orElse(Collections.emptyList())
            .stream()
            .map(String::trim)
            .filter(Predicate.not(String::isEmpty))
            .map(name -> name.toLowerCase(Locale.ROOT))
            .distinct()
            .toList();
    }

    /**
     * Case-insensitive substring pattern. LIKE wildcards in the text match literally. Null when not set.
     */
    private static String instructionsPattern(
        String text
    ) {
        if (text == null || text.isBlank()) {
            return null;
        }
        var escaped = text.trim()
            .toLowerCase(Locale.ROOT)
            .replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_");
        return "%" + escaped + "%";
    }

    private static void applyDetails(
        RecipeEntity recipe,
        RecipeDetails details
    ) {
        var ingredients = normalize(details.ingredients());
        recipe.setName(details.name());
        recipe.setInstructions(details.instructions());
        recipe.setServings(details.servings());
        recipe.getIngredients().clear();
        recipe.getIngredients().addAll(ingredients);
    }

    private static List<IngredientEmbeddable> normalize(
        List<RecipeIngredient> ingredients
    ) {
        var normalized = ingredients.stream().map(RecipeService::normalize).toList();
        requireUniqueNames(normalized);
        return normalized;
    }

    private static IngredientEmbeddable normalize(
        RecipeIngredient ingredient
    ) {
        return new IngredientEmbeddable(
            ingredient.name().trim().toLowerCase(Locale.ROOT),
            ingredient.vegetarian(),
            ingredient.quantity(),
            ingredient.unit()
        );
    }

    private static void requireUniqueNames(
        List<IngredientEmbeddable> ingredients
    ) {
        var seenNames = new HashSet<String>();
        for (var ingredient : ingredients) {
            if (!seenNames.add(ingredient.name())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate ingredient: " + ingredient.name());
            }
        }
    }
}
