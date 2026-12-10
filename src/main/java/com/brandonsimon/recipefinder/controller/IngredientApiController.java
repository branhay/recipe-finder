package com.brandonsimon.recipefinder.controller;

import com.brandonsimon.recipefinder.service.IngredientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** JSON endpoints used by the search box and recipe form for live ingredient suggestions. */
@RestController
@RequestMapping("/api/ingredients")
public class IngredientApiController {

    private final IngredientService ingredientService;

    public IngredientApiController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    /** GET /api/ingredients/autocomplete?q=tom  ->  ["tomato", "tomato puree", ...] */
    @GetMapping("/autocomplete")
    public List<String> autocomplete(@RequestParam(defaultValue = "") String q) {
        return ingredientService.autocomplete(q);
    }

    /** GET /api/ingredients/suggestions?have=egg,onion  ->  ingredients that often go with them */
    @GetMapping("/suggestions")
    public List<String> suggestions(@RequestParam(defaultValue = "") String have) {
        return ingredientService.pairsWellWith(ingredientService.parseList(have), 6);
    }
}
