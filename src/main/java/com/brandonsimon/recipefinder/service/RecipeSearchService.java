package com.brandonsimon.recipefinder.service;

import com.brandonsimon.recipefinder.dto.ExternalRecipeHit;
import com.brandonsimon.recipefinder.dto.RecipeMatch;
import com.brandonsimon.recipefinder.dto.SearchResults;
import com.brandonsimon.recipefinder.model.MealCategory;
import com.brandonsimon.recipefinder.model.Recipe;
import com.brandonsimon.recipefinder.model.RecipeIngredient;
import com.brandonsimon.recipefinder.repository.RecipeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Ingredient-based search.
 * <p>
 * Ranking: recipes using more of the user's ingredients come first; ties go to the
 * recipe that needs fewer extra ingredients, then alphabetical. Pantry staples
 * (salt, water, oil...) can be assumed available so they never count as "missing".
 */
@Service
public class RecipeSearchService {

    private static final Logger log = LoggerFactory.getLogger(RecipeSearchService.class);

    /** Maximum local results shown per search. */
    static final int MAX_LOCAL_RESULTS = 30;

    public static final Set<String> PANTRY_STAPLES = Set.of(
            "salt", "water", "black pepper", "sugar", "oil", "cooking oil", "vegetable oil");

    private final RecipeRepository recipeRepository;
    private final IngredientService ingredientService;
    private final SpoonacularService spoonacularService;
    private final SearchHistoryService historyService;

    public RecipeSearchService(RecipeRepository recipeRepository,
                               IngredientService ingredientService,
                               SpoonacularService spoonacularService,
                               SearchHistoryService historyService) {
        this.recipeRepository = recipeRepository;
        this.ingredientService = ingredientService;
        this.spoonacularService = spoonacularService;
        this.historyService = historyService;
    }

    /**
     * @param rawIngredients free text, comma- or newline-separated
     * @param category       meal filter, or null for any
     * @param assumeStaples  if true, pantry staples are never listed as missing
     * @param username       logged-in user to record history for, or null
     *                       <p>
     *                       Deliberately not one big transaction: the Spoonacular HTTP call should not
     *                       hold a database connection, and history is written in its own transaction.
     */
    public SearchResults search(String rawIngredients, MealCategory category,
                                boolean assumeStaples, String username) {
        List<String> names = ingredientService.parseList(rawIngredients);
        if (names.isEmpty()) {
            return new SearchResults(names, category, List.of(), List.of(), null);
        }

        List<RecipeMatch> local = searchLocal(names, category, assumeStaples);

        List<ExternalRecipeHit> external = List.of();
        String externalError = null;
        if (spoonacularService.isEnabled()) {
            try {
                external = spoonacularService.searchByIngredients(names, category);
            } catch (RestClientException e) {
                log.warn("Spoonacular search failed: {}", e.getMessage());
                externalError = "Online recipe search is unavailable right now, showing saved recipes only.";
            }
        }

        SearchResults results = new SearchResults(names, category, local, external, externalError);
        historyService.record(username, names, category, results.totalCount());
        return results;
    }

    @Transactional(readOnly = true)
    public List<RecipeMatch> searchLocal(List<String> names, MealCategory category, boolean assumeStaples) {
        Set<String> have = ingredientService.expandVariants(names);
        List<Long> ids = recipeRepository.findMatchCounts(have, category).stream()
                .limit(MAX_LOCAL_RESULTS)
                .map(row -> (Long) row[0])
                .toList();
        if (ids.isEmpty()) {
            return List.of();
        }

        Map<Long, Recipe> byId = recipeRepository.findAllWithIngredients(ids).stream()
                .collect(Collectors.toMap(Recipe::getId, Function.identity()));

        List<RecipeMatch> matches = new ArrayList<>();
        for (Long id : ids) {
            Recipe recipe = byId.get(id);
            if (recipe == null) {
                continue;
            }
            List<String> matched = new ArrayList<>();
            List<String> missing = new ArrayList<>();
            for (RecipeIngredient ri : recipe.getIngredients()) {
                String name = ri.getIngredient().getName();
                if (have.contains(name)) {
                    matched.add(name);
                } else if (!(assumeStaples && PANTRY_STAPLES.contains(name))) {
                    missing.add(name);
                }
            }
            matches.add(new RecipeMatch(recipe, matched, missing));
        }

        matches.sort(Comparator
                .comparingInt((RecipeMatch m) -> m.matched().size()).reversed()
                .thenComparingInt(m -> m.missing().size())
                .thenComparing(m -> m.recipe().getTitle(), String.CASE_INSENSITIVE_ORDER));
        return matches;
    }
}
