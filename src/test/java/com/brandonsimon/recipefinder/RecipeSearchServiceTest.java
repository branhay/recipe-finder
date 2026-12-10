package com.brandonsimon.recipefinder;

import com.brandonsimon.recipefinder.dto.RecipeMatch;
import com.brandonsimon.recipefinder.dto.SearchResults;
import com.brandonsimon.recipefinder.model.MealCategory;
import com.brandonsimon.recipefinder.service.IngredientService;
import com.brandonsimon.recipefinder.service.RecipeSearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs against the seeded in-memory database. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:searchtest;DB_CLOSE_DELAY=-1")
class RecipeSearchServiceTest {

    @Autowired
    RecipeSearchService searchService;

    @Autowired
    IngredientService ingredientService;

    @Test
    void parsesAndNormalizesFreeText() {
        assertThat(ingredientService.parseList("Eggs, TOMATOES\n onion ; eggs ,"))
                .containsExactly("egg", "tomato", "onion");
    }

    @Test
    void ranksRecipeNeedingFewestExtrasFirst() {
        SearchResults results = searchService.search("egg, tomato, onion", null, true, null);

        assertThat(results.local()).isNotEmpty();
        RecipeMatch best = results.local().get(0);
        // Masala Omelette and Egg Curry both use all three, but the omelette needs fewer extras
        assertThat(best.recipe().getTitle()).isEqualTo("Masala Omelette");
        assertThat(best.matched()).containsExactlyInAnyOrder("egg", "tomato", "onion");
        // Pantry staples are assumed to be available
        assertThat(best.missing()).doesNotContain("salt", "oil");
    }

    @Test
    void resultsAreSortedByMatchedCountDescending() {
        List<RecipeMatch> local = searchService.search("rice, yogurt, egg", null, true, null).local();
        for (int i = 1; i < local.size(); i++) {
            assertThat(local.get(i - 1).matched().size()).isGreaterThanOrEqualTo(local.get(i).matched().size());
        }
    }

    @Test
    void categoryFilterOnlyReturnsThatMeal() {
        SearchResults results = searchService.search("egg, onion", MealCategory.BREAKFAST, true, null);
        assertThat(results.local()).isNotEmpty()
                .allMatch(m -> m.recipe().getCategory() == MealCategory.BREAKFAST);
        assertThat(results.local()).noneMatch(m -> m.recipe().getTitle().equals("Egg Curry"));
    }

    @Test
    void staplesCountAsMissingWhenRequested() {
        RecipeMatch omelette = searchService.search("egg, tomato, onion", null, false, null).local().stream()
                .filter(m -> m.recipe().getTitle().equals("Masala Omelette"))
                .findFirst().orElseThrow();
        assertThat(omelette.missing()).contains("salt", "oil");
    }

    @Test
    void unknownIngredientsReturnNothing() {
        assertThat(searchService.search("unobtainium", null, true, null).local()).isEmpty();
    }

    @Test
    void suggestsIngredientsThatCoOccur() {
        assertThat(ingredientService.pairsWellWith(List.of("paneer"), 6))
                .isNotEmpty()
                .doesNotContain("paneer", "salt", "oil")
                .contains("garam masala");
    }

    @Test
    void autocompletePrefersPrefixMatches() {
        List<String> names = ingredientService.autocomplete("tom");
        assertThat(names).isNotEmpty();
        assertThat(names.get(0)).startsWith("tom");
    }

    @Test
    void generalIngredientMatchesItsVariants() {
        List<RecipeMatch> local = searchService.search("rice", null, true, null).local();
        assertThat(local).extracting(m -> m.recipe().getTitle())
                .contains("Jeera Rice", "Curd Rice", "Mushroom Risotto");
        assertThat(local.get(0).matched()).anyMatch(n -> n.endsWith("rice"));
    }
}
