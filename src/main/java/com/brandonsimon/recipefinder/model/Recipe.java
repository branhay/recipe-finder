package com.brandonsimon.recipefinder.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recipes", indexes = {
        @Index(name = "idx_recipe_category", columnList = "category"),
        @Index(name = "idx_recipe_external", columnList = "source, external_id")
})
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 10000)
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MealCategory category;

    @Column(name = "prep_minutes")
    private Integer prepMinutes;

    private Integer servings;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Embedded
    private Nutrition nutrition = new Nutrition();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RecipeSource source = RecipeSource.LOCAL;

    /** Spoonacular recipe id, set only for imported recipes. */
    @Column(name = "external_id")
    private Long externalId;

    /** The user who contributed the recipe; null for seed data and imported recipes. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Recipe() {
    }

    public void addIngredient(Ingredient ingredient, String quantity) {
        ingredients.add(new RecipeIngredient(this, ingredient, quantity));
    }

    public void clearIngredients() {
        ingredients.clear();
    }

    public boolean isOwnedBy(String username) {
        return author != null && author.getUsername().equals(username);
    }

    public Long getId() { return id; }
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
    public Nutrition getNutrition() { return nutrition; }
    public void setNutrition(Nutrition nutrition) { this.nutrition = nutrition; }
    public RecipeSource getSource() { return source; }
    public void setSource(RecipeSource source) { this.source = source; }
    public Long getExternalId() { return externalId; }
    public void setExternalId(Long externalId) { this.externalId = externalId; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public List<RecipeIngredient> getIngredients() { return ingredients; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
