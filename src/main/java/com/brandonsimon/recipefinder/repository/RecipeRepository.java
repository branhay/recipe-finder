package com.brandonsimon.recipefinder.repository;

import com.brandonsimon.recipefinder.model.MealCategory;
import com.brandonsimon.recipefinder.model.Recipe;
import com.brandonsimon.recipefinder.model.RecipeSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    /**
     * Core ingredient search: for every recipe that uses at least one of the given
     * ingredients, return [recipeId, matchedIngredientCount], best matches first.
     * A null category means "any meal".
     */
    @Query("""
            select ri.recipe.id, count(distinct ri.ingredient.id)
            from RecipeIngredient ri
            where ri.ingredient.name in :names
              and (:category is null or ri.recipe.category = :category)
            group by ri.recipe.id
            order by count(distinct ri.ingredient.id) desc
            """)
    List<Object[]> findMatchCounts(@Param("names") Collection<String> names,
                                   @Param("category") MealCategory category);

    @Query("""
            select distinct r from Recipe r
            left join fetch r.ingredients ri
            left join fetch ri.ingredient
            where r.id in :ids
            """)
    List<Recipe> findAllWithIngredients(@Param("ids") Collection<Long> ids);

    @Query("""
            select distinct r from Recipe r
            left join fetch r.ingredients ri
            left join fetch ri.ingredient
            left join fetch r.author
            where r.id = :id
            """)
    Optional<Recipe> findDetailedById(@Param("id") Long id);

    List<Recipe> findByAuthorUsernameOrderByCreatedAtDesc(String username);

    List<Recipe> findTop6ByOrderByCreatedAtDesc();

    Optional<Recipe> findBySourceAndExternalId(RecipeSource source, Long externalId);

    long countByCategory(MealCategory category);
}
