package com.brandonsimon.recipefinder.model;

public enum MealCategory {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner");

    private final String label;

    MealCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
