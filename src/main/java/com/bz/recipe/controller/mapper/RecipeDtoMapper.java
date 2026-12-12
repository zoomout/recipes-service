package com.bz.recipe.controller.mapper;

import com.bz.recipe.core.dto.Ingredient;
import com.bz.recipe.core.dto.RecipeRequest;
import com.bz.recipe.core.dto.RecipeResponse;
import com.bz.recipe.service.domain.Recipe;
import com.bz.recipe.service.domain.RecipeDetails;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RecipeDtoMapper {

    RecipeDetails toDomain(
        RecipeRequest request
    );

    RecipeResponse toResponse(
        Recipe recipe
    );

    List<RecipeResponse> toResponses(
        List<Recipe> recipes
    );

    default String unitValue(
        Ingredient.UnitEnum unit
    ) {
        return unit.getValue();
    }

    default Ingredient.UnitEnum toUnit(
        String unit
    ) {
         return Ingredient.UnitEnum.fromValue(unit);
    }

}
