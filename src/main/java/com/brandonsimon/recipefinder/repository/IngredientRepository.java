package com.brandonsimon.recipefinder.repository;

import com.brandonsimon.recipefinder.model.Ingredient;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    Optional<Ingredient> findByName(String name);

    /** Variants of a general ingredient, e.g. suffix " rice" finds "basmati rice", "cooked rice". */
    List<Ingredient> findByNameEndingWith(String suffix);

    /** Autocomplete: names that start with the typed prefix. */
    List<Ingredient> findTop8ByNameStartingWithOrderByNameAsc(String prefix);

    /** Autocomplete fallback: names that contain the typed text anywhere. */
    List<Ingredient> findTop8ByNameContainingOrderByNameAsc(String fragment);

    /**
     * "Pairs well with" suggestions: ingredients that most often appear in the same
     * recipes as the given ones. Returns rows of [name, sharedRecipeCount].
     */
    @Query("""
            select ri2.ingredient.name, count(distinct ri2.recipe.id)
            from RecipeIngredient ri1
            join RecipeIngredient ri2 on ri1.recipe.id = ri2.recipe.id
            where ri1.ingredient.name in :names
              and ri2.ingredient.name not in :names
            group by ri2.ingredient.name
            order by count(distinct ri2.recipe.id) desc, ri2.ingredient.name asc
            """)
    List<Object[]> findCoOccurring(@Param("names") Collection<String> names, Pageable pageable);

    /** Most-used ingredients across all recipes, for the home page quick-add chips. */
    @Query("""
            select ri.ingredient.name, count(ri.id)
            from RecipeIngredient ri
            group by ri.ingredient.name
            order by count(ri.id) desc, ri.ingredient.name asc
            """)
    List<Object[]> findMostUsed(Pageable pageable);
}
