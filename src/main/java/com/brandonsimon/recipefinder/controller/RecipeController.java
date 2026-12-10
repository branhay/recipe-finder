package com.brandonsimon.recipefinder.controller;

import com.brandonsimon.recipefinder.dto.RecipeForm;
import com.brandonsimon.recipefinder.model.Ingredient;
import com.brandonsimon.recipefinder.model.MealCategory;
import com.brandonsimon.recipefinder.model.Recipe;
import com.brandonsimon.recipefinder.service.RecipeSearchService;
import com.brandonsimon.recipefinder.service.RecipeService;
import com.brandonsimon.recipefinder.service.SpoonacularService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
public class RecipeController {

    private static final Logger log = LoggerFactory.getLogger(RecipeController.class);

    private final RecipeService recipeService;
    private final SpoonacularService spoonacularService;

    public RecipeController(RecipeService recipeService, SpoonacularService spoonacularService) {
        this.recipeService = recipeService;
        this.spoonacularService = spoonacularService;
    }

    @GetMapping("/recipes/{id}")
    public String view(@PathVariable Long id,
                       @RequestParam(required = false) String have,
                       @AuthenticationPrincipal UserDetails user,
                       Model model) {
        Recipe recipe = recipeService.getDetailed(id);
        model.addAttribute("recipe", recipe);
        model.addAttribute("canEdit", user != null && recipe.isOwnedBy(user.getUsername()));
        // When arriving from a search, highlight which ingredients the user already has
        model.addAttribute("have", have == null ? List.of()
                : Arrays.stream(have.split(",")).map(Ingredient::normalize).filter(n -> !n.isEmpty()).toList());
        model.addAttribute("staples", RecipeSearchService.PANTRY_STAPLES);
        return "recipes/detail";
    }

    /** Opens a Spoonacular search hit: imports it on first view, then shows the local copy. */
    @GetMapping("/recipes/external/{externalId}")
    public String viewExternal(@PathVariable long externalId,
                               @RequestParam(required = false) MealCategory category,
                               @RequestParam(required = false) String have,
                               RedirectAttributes redirect) {
        try {
            Recipe recipe = spoonacularService.importRecipe(externalId, category);
            if (have != null && !have.isBlank()) {
                redirect.addAttribute("have", have);
            }
            return "redirect:/recipes/" + recipe.getId();
        } catch (RestClientException | IllegalStateException e) {
            log.warn("Could not import Spoonacular recipe {}: {}", externalId, e.getMessage());
            redirect.addFlashAttribute("error", "That online recipe couldn't be loaded right now. Please try again later.");
            return "redirect:/";
        }
    }

    @GetMapping("/recipes/new")
    public String newForm(Model model) {
        RecipeForm form = new RecipeForm();
        form.setIngredientNames(new ArrayList<>(List.of("", "", "")));
        form.setQuantities(new ArrayList<>(List.of("", "", "")));
        model.addAttribute("form", form);
        model.addAttribute("editing", false);
        return "recipes/form";
    }

    @PostMapping("/recipes/new")
    public String create(@Valid @ModelAttribute("form") RecipeForm form,
                         BindingResult errors,
                         @AuthenticationPrincipal UserDetails user,
                         Model model,
                         RedirectAttributes redirect) {
        recipeService.validateIngredients(form, errors);
        if (errors.hasErrors()) {
            model.addAttribute("editing", false);
            return "recipes/form";
        }
        Recipe saved = recipeService.create(form, user.getUsername());
        redirect.addFlashAttribute("message", "Thanks! Your recipe was published.");
        return "redirect:/recipes/" + saved.getId();
    }

    @GetMapping("/recipes/{id}/edit")
    public String editForm(@PathVariable Long id, @AuthenticationPrincipal UserDetails user, Model model) {
        Recipe recipe = recipeService.requireOwned(id, user.getUsername());
        model.addAttribute("form", recipeService.toForm(recipe));
        model.addAttribute("recipeId", id);
        model.addAttribute("editing", true);
        return "recipes/form";
    }

    @PostMapping("/recipes/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") RecipeForm form,
                         BindingResult errors,
                         @AuthenticationPrincipal UserDetails user,
                         Model model,
                         RedirectAttributes redirect) {
        recipeService.requireOwned(id, user.getUsername()); // check ownership before showing errors too
        recipeService.validateIngredients(form, errors);
        if (errors.hasErrors()) {
            model.addAttribute("recipeId", id);
            model.addAttribute("editing", true);
            return "recipes/form";
        }
        recipeService.update(id, form, user.getUsername());
        redirect.addFlashAttribute("message", "Recipe updated.");
        return "redirect:/recipes/" + id;
    }

    @PostMapping("/recipes/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails user, RedirectAttributes redirect) {
        recipeService.delete(id, user.getUsername());
        redirect.addFlashAttribute("message", "Recipe deleted.");
        return "redirect:/my-recipes";
    }

    @GetMapping("/my-recipes")
    public String myRecipes(@AuthenticationPrincipal UserDetails user, Model model) {
        model.addAttribute("recipes", recipeService.byAuthor(user.getUsername()));
        return "recipes/mine";
    }
}
