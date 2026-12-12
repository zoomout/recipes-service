package com.bz.recipe.service;

import com.bz.recipe.repository.entity.RecipeEntity;
import com.bz.recipe.service.domain.Recipe;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RecipeEntityMapper {

    Recipe toDomain(
        RecipeEntity entity
    );
}
