package com.brandonsimon.recipefinder.dto;

import com.brandonsimon.recipefinder.model.Recipe;

import java.util.List;

/**
 * One local search hit: the recipe plus which of its ingredients the user has and which they still need.
 */
public record RecipeMatch(Recipe recipe, List<String> matched, List<String> missing) {

    public int matchPercent() {
        int total = matched.size() + missing.size();
        return total == 0 ? 0 : Math.round(100f * matched.size() / total);
    }
}
