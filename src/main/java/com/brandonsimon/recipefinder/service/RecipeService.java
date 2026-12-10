package com.brandonsimon.recipefinder.service;

import com.brandonsimon.recipefinder.dto.RecipeForm;
import com.brandonsimon.recipefinder.model.*;
import com.brandonsimon.recipefinder.repository.RecipeRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;

import java.util.*;

/** Create, read, update and delete for user-contributed recipes. */
@Service
public class RecipeService {

    static final int MAX_INGREDIENT_ROWS = 40;

    private final RecipeRepository recipeRepository;
    private final IngredientService ingredientService;
    private final UserService userService;

    public RecipeService(RecipeRepository recipeRepository,
                         IngredientService ingredientService,
                         UserService userService) {
        this.recipeRepository = recipeRepository;
        this.ingredientService = ingredientService;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Recipe getDetailed(Long id) {
        return recipeRepository.findDetailedById(id)
                .orElseThrow(() -> new NotFoundException("Recipe " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Recipe> byAuthor(String username) {
        return recipeRepository.findByAuthorUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional(readOnly = true)
    public List<Recipe> newest() {
        return recipeRepository.findTop6ByOrderByCreatedAtDesc();
    }

    /** Ingredient rows are dynamic, so bean validation can't cover them; check them here. */
    public void validateIngredients(RecipeForm form, Errors errors) {
        List<String[]> rows = ingredientRows(form);
        if (rows.isEmpty()) {
            errors.rejectValue("ingredientNames", "required", "Add at least one ingredient");
        } else if (rows.size() > MAX_INGREDIENT_ROWS) {
            errors.rejectValue("ingredientNames", "tooMany", "A recipe can have at most " + MAX_INGREDIENT_ROWS + " ingredients");
        }
        for (String[] row : rows) {
            if (row[0].length() > 80) {
                errors.rejectValue("ingredientNames", "tooLong", "Ingredient names must be under 80 characters");
                break;
            }
            if (row[1] != null && row[1].length() > 60) {
                errors.rejectValue("ingredientNames", "tooLong", "Quantities must be under 60 characters");
                break;
            }
        }
    }

    @Transactional
    public Recipe create(RecipeForm form, String username) {
        Recipe recipe = new Recipe();
        recipe.setAuthor(userService.require(username));
        apply(form, recipe);
        return recipeRepository.save(recipe);
    }

    @Transactional
    public Recipe update(Long id, RecipeForm form, String username) {
        Recipe recipe = requireOwned(id, username);
        recipe.clearIngredients();
        recipeRepository.flush(); // delete the old ingredient rows before inserting the new set
        apply(form, recipe);
        return recipe;
    }

    @Transactional
    public void delete(Long id, String username) {
        recipeRepository.delete(requireOwned(id, username));
    }

    @Transactional(readOnly = true)
    public Recipe requireOwned(Long id, String username) {
        Recipe recipe = getDetailed(id);
        if (!recipe.isOwnedBy(username)) {
            throw new AccessDeniedException("You can only change recipes you contributed");
        }
        return recipe;
    }

    public RecipeForm toForm(Recipe r) {
        RecipeForm f = new RecipeForm();
        f.setTitle(r.getTitle());
        f.setDescription(r.getDescription());
        f.setInstructions(r.getInstructions());
        f.setCategory(r.getCategory());
        f.setPrepMinutes(r.getPrepMinutes());
        f.setServings(r.getServings());
        f.setImageUrl(r.getImageUrl());
        Nutrition n = r.getNutrition();
        if (n != null) {
            f.setCalories(n.getCalories());
            f.setProteinGrams(n.getProteinGrams());
            f.setCarbsGrams(n.getCarbsGrams());
            f.setFatGrams(n.getFatGrams());
        }
        List<String> names = new ArrayList<>();
        List<String> qty = new ArrayList<>();
        for (RecipeIngredient ri : r.getIngredients()) {
            names.add(ri.getIngredient().getName());
            qty.add(ri.getQuantity() == null ? "" : ri.getQuantity());
        }
        f.setIngredientNames(names);
        f.setQuantities(qty);
        return f;
    }

    private void apply(RecipeForm form, Recipe recipe) {
        recipe.setTitle(form.getTitle().trim());
        recipe.setDescription(blankToNull(form.getDescription()));
        recipe.setInstructions(form.getInstructions().trim());
        recipe.setCategory(form.getCategory());
        recipe.setPrepMinutes(form.getPrepMinutes());
        recipe.setServings(form.getServings());
        recipe.setImageUrl(blankToNull(form.getImageUrl()));
        recipe.setNutrition(new Nutrition(form.getCalories(), form.getProteinGrams(),
                form.getCarbsGrams(), form.getFatGrams()));
        for (String[] row : ingredientRows(form)) {
            recipe.addIngredient(ingredientService.getOrCreate(row[0]), row[1]);
        }
    }

    /** Zips the two parallel lists, drops blank rows and repeated ingredients. Returns [name, quantity-or-null]. */
    static List<String[]> ingredientRows(RecipeForm form) {
        List<String> names = form.getIngredientNames() == null ? List.of() : form.getIngredientNames();
        List<String> qty = form.getQuantities() == null ? List.of() : form.getQuantities();
        Map<String, String[]> rows = new LinkedHashMap<>();
        for (int i = 0; i < names.size(); i++) {
            String name = Ingredient.normalize(names.get(i));
            if (name.isEmpty() || rows.containsKey(name)) {
                continue;
            }
            String q = i < qty.size() ? blankToNull(qty.get(i)) : null;
            rows.put(name, new String[]{name, q});
        }
        return new ArrayList<>(rows.values());
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
