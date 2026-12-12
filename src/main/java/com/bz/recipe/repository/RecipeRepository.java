package com.bz.recipe.repository;

import com.bz.recipe.repository.entity.RecipeEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeRepository extends JpaRepository<RecipeEntity, UUID> {
}
