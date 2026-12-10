package com.brandonsimon.recipefinder.controller;

import com.brandonsimon.recipefinder.model.MealCategory;
import com.brandonsimon.recipefinder.service.SpoonacularService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Model attributes every page needs (nav filters, feature flags). */
@ControllerAdvice
public class GlobalModelAdvice {

    private final SpoonacularService spoonacularService;

    public GlobalModelAdvice(SpoonacularService spoonacularService) {
        this.spoonacularService = spoonacularService;
    }

    @ModelAttribute("categories")
    public MealCategory[] categories() {
        return MealCategory.values();
    }

    @ModelAttribute("spoonacularEnabled")
    public boolean spoonacularEnabled() {
        return spoonacularService.isEnabled();
    }
}
