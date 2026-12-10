package com.brandonsimon.recipefinder.service;

import com.brandonsimon.recipefinder.model.Ingredient;
import com.brandonsimon.recipefinder.repository.IngredientRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class IngredientService {

    /** Cap on how many ingredients one search can include, to keep queries cheap. */
    public static final int MAX_SEARCH_INGREDIENTS = 20;

    private final IngredientRepository ingredientRepository;

    public IngredientService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    /**
     * Turns free text like "Eggs, tomato\n onions" into a de-duplicated list of
     * normalized names: [egg, tomato, onion]. Order of first appearance is kept.
     */
    public List<String> parseList(String input) {
        if (input == null || input.isBlank()) {
            return List.of();
        }
        LinkedHashSet<String> names = new LinkedHashSet<>();
        for (String part : input.split("[,;\\n]+")) {
            String name = Ingredient.normalize(part);
            if (!name.isEmpty()) {
                names.add(name);
            }
            if (names.size() == MAX_SEARCH_INGREDIENTS) {
                break;
            }
        }
        return List.copyOf(names);
    }

    /**
     * Widens a search so a general ingredient also matches its specific variants:
     * "rice" -> rice, basmati rice, cooked rice; "chilli" -> green chilli, dried red chilli.
     */
    @Transactional(readOnly = true)
    public Set<String> expandVariants(Collection<String> names) {
        Set<String> out = new LinkedHashSet<>(names);
        for (String name : names) {
            ingredientRepository.findByNameEndingWith(" " + name).forEach(i -> out.add(i.getName()));
        }
        return out;
    }

    @Transactional
    public Ingredient getOrCreate(String rawName) {
        String name = Ingredient.normalize(rawName);
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Ingredient name is empty");
        }
        return ingredientRepository.findByName(name)
                .orElseGet(() -> ingredientRepository.save(new Ingredient(name)));
    }

    /** Autocomplete: prefix matches first, then substring matches, at most 8. */
    @Transactional(readOnly = true)
    public List<String> autocomplete(String typed) {
        String q = typed == null ? "" : typed.toLowerCase().trim().replaceAll("\\s+", " ");
        if (q.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<String> out = new LinkedHashSet<>();
        ingredientRepository.findTop8ByNameStartingWithOrderByNameAsc(q).forEach(i -> out.add(i.getName()));
        if (out.size() < 8) {
            for (Ingredient i : ingredientRepository.findTop8ByNameContainingOrderByNameAsc(q)) {
                out.add(i.getName());
                if (out.size() == 8) {
                    break;
                }
            }
        }
        return List.copyOf(out);
    }

    /** Smart suggestions: ingredients that most often share recipes with the ones already entered. */
    @Transactional(readOnly = true)
    public List<String> pairsWellWith(Collection<String> names, int limit) {
        if (names == null || names.isEmpty()) {
            return List.of();
        }
        // Fetch extra rows so we still have `limit` after dropping pantry staples (salt, oil...)
        int fetch = limit + RecipeSearchService.PANTRY_STAPLES.size();
        return ingredientRepository.findCoOccurring(expandVariants(names), PageRequest.of(0, fetch)).stream()
                .map(row -> (String) row[0])
                .filter(n -> !RecipeSearchService.PANTRY_STAPLES.contains(n))
                .limit(limit)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> mostUsed(int limit) {
        return ingredientRepository.findMostUsed(PageRequest.of(0, limit)).stream()
                .map(row -> (String) row[0])
                .toList();
    }
}
