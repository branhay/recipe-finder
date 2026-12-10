package com.brandonsimon.recipefinder.dto;

import com.brandonsimon.recipefinder.model.MealCategory;
import jakarta.validation.constraints.*;

import java.util.ArrayList;
import java.util.List;

/** Backing object for the create / edit recipe form. Ingredient rows are two parallel lists. */
public class RecipeForm {

    @NotBlank(message = "Title is required")
    @Size(max = 150)
    private String title;

    @Size(max = 500, message = "Keep the description under 500 characters")
    private String description;

    @NotBlank(message = "Instructions are required")
    @Size(max = 10000)
    private String instructions;

    @NotNull(message = "Pick a meal category")
    private MealCategory category;

    @Min(value = 1, message = "Prep time must be at least 1 minute")
    @Max(value = 1440)
    private Integer prepMinutes;

    @Min(value = 1, message = "Servings must be at least 1")
    @Max(value = 50)
    private Integer servings;

    @Size(max = 500)
    @Pattern(regexp = "^$|^https?://.+", message = "Image URL must start with http:// or https://")
    private String imageUrl;

    @Min(0) @Max(5000)
    private Integer calories;

    @DecimalMin("0.0") @DecimalMax("500.0")
    private Double proteinGrams;

    @DecimalMin("0.0") @DecimalMax("1000.0")
    private Double carbsGrams;

    @DecimalMin("0.0") @DecimalMax("500.0")
    private Double fatGrams;

    private List<String> ingredientNames = new ArrayList<>();
    private List<String> quantities = new ArrayList<>();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public MealCategory getCategory() { return category; }
    public void setCategory(MealCategory category) { this.category = category; }
    public Integer getPrepMinutes() { return prepMinutes; }
    public void setPrepMinutes(Integer prepMinutes) { this.prepMinutes = prepMinutes; }
    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Integer getCalories() { return calories; }
    public void setCalories(Integer calories) { this.calories = calories; }
    public Double getProteinGrams() { return proteinGrams; }
    public void setProteinGrams(Double proteinGrams) { this.proteinGrams = proteinGrams; }
    public Double getCarbsGrams() { return carbsGrams; }
    public void setCarbsGrams(Double carbsGrams) { this.carbsGrams = carbsGrams; }
    public Double getFatGrams() { return fatGrams; }
    public void setFatGrams(Double fatGrams) { this.fatGrams = fatGrams; }
    public List<String> getIngredientNames() { return ingredientNames; }
    public void setIngredientNames(List<String> ingredientNames) { this.ingredientNames = ingredientNames; }
    public List<String> getQuantities() { return quantities; }
    public void setQuantities(List<String> quantities) { this.quantities = quantities; }
}
