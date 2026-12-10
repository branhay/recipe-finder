package com.brandonsimon.recipefinder.dto;

import com.brandonsimon.recipefinder.model.MealCategory;

import java.util.List;

/**
 * Everything the results page needs.
 *
 * @param ingredients   the normalized ingredients that were searched
 * @param category      the meal filter, or null for any meal
 * @param local         ranked matches from the local database
 * @param external      extra matches from Spoonacular (empty when the API is disabled or failed)
 * @param externalError a user-facing message if the Spoonacular call failed, otherwise null
 */
public record SearchResults(List<String> ingredients,
                            MealCategory category,
                            List<RecipeMatch> local,
                            List<ExternalRecipeHit> external,
                            String externalError) {

    public int totalCount() {
        return local.size() + external.size();
    }
}
