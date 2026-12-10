package com.brandonsimon.recipefinder.controller;

import com.brandonsimon.recipefinder.service.IngredientService;
import com.brandonsimon.recipefinder.service.RecipeService;
import com.brandonsimon.recipefinder.service.SearchHistoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final IngredientService ingredientService;
    private final RecipeService recipeService;
    private final SearchHistoryService historyService;

    public HomeController(IngredientService ingredientService,
                          RecipeService recipeService,
                          SearchHistoryService historyService) {
        this.ingredientService = ingredientService;
        this.recipeService = recipeService;
        this.historyService = historyService;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal UserDetails user, Model model) {
        model.addAttribute("popularIngredients", ingredientService.mostUsed(14));
        model.addAttribute("newestRecipes", recipeService.newest());
        if (user != null) {
            model.addAttribute("recentSearches", historyService.lastFew(user.getUsername(), 4));
        }
        return "index";
    }
}
