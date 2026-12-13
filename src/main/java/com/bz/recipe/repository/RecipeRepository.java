package com.bz.recipe.repository;

import com.bz.recipe.repository.entity.RecipeEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecipeRepository extends JpaRepository<RecipeEntity, UUID> {

    @Query("""
        SELECT r FROM RecipeEntity r
        WHERE (:vegetarian IS NULL
               OR (:vegetarian = TRUE AND NOT EXISTS (SELECT 1 FROM r.ingredients i WHERE i.vegetarian = FALSE))
               OR (:vegetarian = FALSE AND EXISTS (SELECT 1 FROM r.ingredients i WHERE i.vegetarian = FALSE)))
          AND (:servings IS NULL OR r.servings = :servings)
          AND (:excludedCount = 0 OR NOT EXISTS (
               SELECT 1 FROM r.ingredients i WHERE i.name IN :excluded))
          AND (:includedCount = 0 OR r.id IN (
               SELECT r2.id FROM RecipeEntity r2 JOIN r2.ingredients i
               WHERE i.name IN :included
               GROUP BY r2.id
               HAVING COUNT(i) = :includedCount))
          AND (:instructionsPattern IS NULL OR LOWER(r.instructions) LIKE :instructionsPattern ESCAPE '!')
        """)
    Slice<RecipeEntity> search(
        @Param("vegetarian") Boolean vegetarian,
        @Param("servings") Integer servings,
        @Param("excluded") List<String> excluded,
        @Param("excludedCount") long excludedCount,
        @Param("included") List<String> included,
        @Param("includedCount") long includedCount,
        @Param("instructionsPattern") String instructionsPattern,
        Pageable pageable
    );
}
