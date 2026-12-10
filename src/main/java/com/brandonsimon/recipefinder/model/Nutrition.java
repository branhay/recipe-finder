package com.brandonsimon.recipefinder.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Nutrition facts per serving. All fields are optional. */
@Embeddable
public class Nutrition {

    @Column(name = "calories")
    private Integer calories;

    @Column(name = "protein_g")
    private Double proteinGrams;

    @Column(name = "carbs_g")
    private Double carbsGrams;

    @Column(name = "fat_g")
    private Double fatGrams;

    public Nutrition() {
    }

    public Nutrition(Integer calories, Double proteinGrams, Double carbsGrams, Double fatGrams) {
        this.calories = calories;
        this.proteinGrams = proteinGrams;
        this.carbsGrams = carbsGrams;
        this.fatGrams = fatGrams;
    }

    public boolean isPresent() {
        return calories != null || proteinGrams != null || carbsGrams != null || fatGrams != null;
    }

    public Integer getCalories() { return calories; }
    public void setCalories(Integer calories) { this.calories = calories; }
    public Double getProteinGrams() { return proteinGrams; }
    public void setProteinGrams(Double proteinGrams) { this.proteinGrams = proteinGrams; }
    public Double getCarbsGrams() { return carbsGrams; }
    public void setCarbsGrams(Double carbsGrams) { this.carbsGrams = carbsGrams; }
    public Double getFatGrams() { return fatGrams; }
    public void setFatGrams(Double fatGrams) { this.fatGrams = fatGrams; }
}
