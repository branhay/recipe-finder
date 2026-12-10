package com.brandonsimon.recipefinder;

import com.brandonsimon.recipefinder.model.Ingredient;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class IngredientNormalizeTest {

    @ParameterizedTest
    @CsvSource({
            "Tomatoes,          tomato",
            "'  EGGS ',         egg",
            "onions,            onion",
            "Cherry Tomatoes,   cherry tomato",
            "berries,           berry",
            "peaches,           peach",
            "curry leaves,      curry leaf",
            "green chillies,    green chilli",
            "hummus,            hummus",
            "oats,              oats",
            "rice,              rice",
            "'olive   oil',     olive oil",
            "'salt!',           salt"
    })
    void normalizesToCanonicalSingular(String raw, String expected) {
        assertThat(Ingredient.normalize(raw)).isEqualTo(expected);
    }
}
