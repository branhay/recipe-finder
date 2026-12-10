package com.brandonsimon.recipefinder.controller;

import com.brandonsimon.recipefinder.dto.SearchResults;
import com.brandonsimon.recipefinder.model.MealCategory;
import com.brandonsimon.recipefinder.service.IngredientService;
import com.brandonsimon.recipefinder.service.RecipeSearchService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SearchController {

    private final RecipeSearchService searchService;
    private final IngredientService ingredientService;

    public SearchController(RecipeSearchService searchService, IngredientService ingredientService) {
        this.searchService = searchService;
        this.ingredientService = ingredientService;
    }

    /**
     * GET so results are bookmarkable and shareable, e.g.
     * /search?ingredients=egg,tomato,onion&category=BREAKFAST
     */
    @GetMapping("/search")
    public String search(@RequestParam(defaultValue = "") String ingredients,
                         @RequestParam(required = false) MealCategory category,
                         @RequestParam(defaultValue = "false") boolean showStaples,
                         @AuthenticationPrincipal UserDetails user,
                         Model model) {
        if (ingredients.isBlank()) {
            return "redirect:/";
        }
        // By default pantry staples (salt, oil, water...) are assumed to be at hand.
        // A checkbox (absent = unchecked) lets the user list them as missing too.
        SearchResults results = searchService.search(ingredients, category, !showStaples,
                user == null ? null : user.getUsername());

        model.addAttribute("results", results);
        model.addAttribute("query", String.join(", ", results.ingredients()));
        model.addAttribute("selectedCategory", category);
        model.addAttribute("showStaples", showStaples);
        model.addAttribute("pairsWellWith", ingredientService.pairsWellWith(results.ingredients(), 6));
        return "search-results";
    }
}
