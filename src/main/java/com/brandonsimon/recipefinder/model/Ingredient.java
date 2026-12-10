package com.brandonsimon.recipefinder.model;

import jakarta.persistence.*;

import java.util.Map;
import java.util.Set;

/**
 * A canonical ingredient name. Names are normalized (lowercase, single spaces, simple
 * singular form) so that "Tomatoes", "tomato" and " TOMATO " all match the same row.
 */
@Entity
@Table(name = "ingredients")
public class Ingredient {

    /** Words that end in "s" but are not plurals. */
    private static final Set<String> KEEP_AS_IS = Set.of(
            "hummus", "asparagus", "couscous", "molasses", "oats", "swiss", "greens",
            "lentils", "brussels", "grits", "citrus", "ghee", "cheese", "rice", "jus");

    /** Irregular plurals the simple rules would get wrong. */
    private static final Map<String, String> IRREGULAR = Map.of(
            "chillies", "chilli",
            "chilies", "chili",
            "leaves", "leaf",
            "loaves", "loaf",
            "knives", "knife");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    protected Ingredient() {
    }

    public Ingredient(String name) {
        this.name = normalize(name);
    }

    /**
     * Lowercases, trims, collapses whitespace, strips stray punctuation and singularizes the
     * last word ("cherry tomatoes" -> "cherry tomato").
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String cleaned = raw.toLowerCase()
                .replaceAll("[^a-z0-9\\s'-]", " ")
                .trim()
                .replaceAll("\\s+", " ");
        if (cleaned.isEmpty()) {
            return cleaned;
        }
        int lastSpace = cleaned.lastIndexOf(' ');
        String head = lastSpace < 0 ? "" : cleaned.substring(0, lastSpace + 1);
        String last = lastSpace < 0 ? cleaned : cleaned.substring(lastSpace + 1);
        return head + singular(last);
    }

    static String singular(String word) {
        if (word.length() <= 3 || KEEP_AS_IS.contains(word)) {
            return word;
        }
        if (IRREGULAR.containsKey(word)) {
            return IRREGULAR.get(word);
        }
        if (word.endsWith("oes")) {                       // tomatoes, potatoes
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("ies")) {                       // berries, cherries
            return word.substring(0, word.length() - 3) + "y";
        }
        if (word.endsWith("ches") || word.endsWith("shes")) { // peaches, radishes
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("s") && !word.endsWith("ss") && !word.endsWith("us")) { // eggs, onions
            return word.substring(0, word.length() - 1);
        }
        return word;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
