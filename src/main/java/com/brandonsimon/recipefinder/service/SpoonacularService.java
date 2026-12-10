package com.brandonsimon.recipefinder.service;

import com.brandonsimon.recipefinder.dto.ExternalRecipeHit;
import com.brandonsimon.recipefinder.model.*;
import com.brandonsimon.recipefinder.repository.RecipeRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.HtmlUtils;

import java.util.*;

/**
 * Optional integration with the Spoonacular recipe API (https://spoonacular.com/food-api).
 * When no API key is configured, every method is a no-op and the app runs on its own database.
 * External recipes are imported into the local database the first time someone opens them,
 * so repeat views cost no API quota.
 */
@Service
public class SpoonacularService {

    private static final Logger log = LoggerFactory.getLogger(SpoonacularService.class);

    private final RestClient client;
    private final String apiKey;
    private final int maxResults;
    private final RecipeRepository recipeRepository;
    private final IngredientService ingredientService;

    public SpoonacularService(@Value("${spoonacular.api-key:}") String apiKey,
                              @Value("${spoonacular.base-url:https://api.spoonacular.com}") String baseUrl,
                              @Value("${spoonacular.max-results:6}") int maxResults,
                              RestClient.Builder builder,
                              RecipeRepository recipeRepository,
                              IngredientService ingredientService) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(4000);
        factory.setReadTimeout(8000);
        this.client = builder.baseUrl(baseUrl).requestFactory(factory).build();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.maxResults = maxResults;
        this.recipeRepository = recipeRepository;
        this.ingredientService = ingredientService;
    }

    public boolean isEnabled() {
        return !apiKey.isEmpty();
    }

    /**
     * Searches Spoonacular for recipes that use the given ingredients, ranked by how many
     * of them each recipe uses. Recipes already imported locally are skipped so they are
     * not shown twice.
     */
    public List<ExternalRecipeHit> searchByIngredients(List<String> ingredients, MealCategory category) {
        if (!isEnabled() || ingredients.isEmpty()) {
            return List.of();
        }
        JsonNode body = client.get()
                .uri(b -> {
                    b.path("/recipes/complexSearch")
                            .queryParam("apiKey", apiKey)
                            .queryParam("includeIngredients", String.join(",", ingredients))
                            .queryParam("fillIngredients", true)
                            .queryParam("sort", "max-used-ingredients")
                            .queryParam("number", maxResults);
                    String type = toSpoonacularType(category);
                    if (type != null) {
                        b.queryParam("type", type);
                    }
                    return b.build();
                })
                .retrieve()
                .body(JsonNode.class);

        List<ExternalRecipeHit> hits = new ArrayList<>();
        if (body == null || !body.has("results")) {
            return hits;
        }
        for (JsonNode r : body.get("results")) {
            long id = r.path("id").asLong();
            if (recipeRepository.findBySourceAndExternalId(RecipeSource.SPOONACULAR, id).isPresent()) {
                continue; // already imported; the local search shows it
            }
            List<String> missed = new ArrayList<>();
            for (JsonNode m : r.path("missedIngredients")) {
                missed.add(Ingredient.normalize(m.path("name").asText()));
            }
            hits.add(new ExternalRecipeHit(
                    id,
                    r.path("title").asText("Untitled recipe"),
                    r.path("image").asText(null),
                    r.path("usedIngredientCount").asInt(),
                    r.path("missedIngredientCount").asInt(),
                    missed));
        }
        return hits;
    }

    /**
     * Returns the local copy of a Spoonacular recipe, fetching and saving it (with nutrition)
     * on first access.
     */
    @Transactional
    public Recipe importRecipe(long externalId, MealCategory fallbackCategory) {
        Optional<Recipe> existing = recipeRepository.findBySourceAndExternalId(RecipeSource.SPOONACULAR, externalId);
        if (existing.isPresent()) {
            return existing.get();
        }
        if (!isEnabled()) {
            throw new IllegalStateException("Spoonacular integration is not configured");
        }
        JsonNode info = client.get()
                .uri(b -> b.path("/recipes/{id}/information")
                        .queryParam("apiKey", apiKey)
                        .queryParam("includeNutrition", true)
                        .build(externalId))
                .retrieve()
                .body(JsonNode.class);
        if (info == null) {
            throw new RestClientException("Empty response from Spoonacular");
        }

        Recipe recipe = new Recipe();
        recipe.setSource(RecipeSource.SPOONACULAR);
        recipe.setExternalId(externalId);
        recipe.setTitle(truncate(info.path("title").asText("Untitled recipe"), 150));
        recipe.setDescription(truncate(stripHtml(info.path("summary").asText("")), 500));
        recipe.setInstructions(truncate(buildInstructions(info), 10000));
        recipe.setCategory(categoryFrom(info.path("dishTypes"), fallbackCategory));
        recipe.setPrepMinutes(positiveOrNull(info.path("readyInMinutes").asInt()));
        recipe.setServings(positiveOrNull(info.path("servings").asInt()));
        recipe.setImageUrl(info.path("image").asText(null));
        recipe.setNutrition(nutritionFrom(info.path("nutrition").path("nutrients")));

        Set<String> seen = new HashSet<>();
        for (JsonNode ing : info.path("extendedIngredients")) {
            String rawName = ing.hasNonNull("nameClean") ? ing.get("nameClean").asText() : ing.path("name").asText();
            String name = Ingredient.normalize(rawName);
            if (name.isEmpty() || !seen.add(name)) {
                continue;
            }
            recipe.addIngredient(ingredientService.getOrCreate(name), formatAmount(ing));
        }
        log.info("Imported Spoonacular recipe {} ('{}')", externalId, recipe.getTitle());
        return recipeRepository.save(recipe);
    }

    private static String toSpoonacularType(MealCategory category) {
        if (category == null) {
            return null;
        }
        return switch (category) {
            case BREAKFAST -> "breakfast";
            case LUNCH, DINNER -> "main course";
        };
    }

    private static MealCategory categoryFrom(JsonNode dishTypes, MealCategory fallback) {
        Set<String> types = new HashSet<>();
        dishTypes.forEach(t -> types.add(t.asText().toLowerCase()));
        if (types.contains("breakfast") || types.contains("brunch") || types.contains("morning meal")) {
            return MealCategory.BREAKFAST;
        }
        if (types.contains("lunch")) {
            return MealCategory.LUNCH;
        }
        if (types.contains("dinner")) {
            return MealCategory.DINNER;
        }
        return fallback != null ? fallback : MealCategory.DINNER;
    }

    private static Nutrition nutritionFrom(JsonNode nutrients) {
        Nutrition n = new Nutrition();
        for (JsonNode x : nutrients) {
            double amount = x.path("amount").asDouble();
            switch (x.path("name").asText()) {
                case "Calories" -> n.setCalories((int) Math.round(amount));
                case "Protein" -> n.setProteinGrams(round1(amount));
                case "Carbohydrates" -> n.setCarbsGrams(round1(amount));
                case "Fat" -> n.setFatGrams(round1(amount));
                default -> { }
            }
        }
        return n;
    }

    private static String buildInstructions(JsonNode info) {
        JsonNode analyzed = info.path("analyzedInstructions");
        if (analyzed.isArray() && !analyzed.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            int n = 1;
            for (JsonNode block : analyzed) {
                for (JsonNode step : block.path("steps")) {
                    sb.append(n++).append(". ").append(step.path("step").asText().trim()).append('\n');
                }
            }
            if (!sb.isEmpty()) {
                return sb.toString().trim();
            }
        }
        String plain = stripHtml(info.path("instructions").asText(""));
        if (!plain.isBlank()) {
            return plain;
        }
        String url = info.path("sourceUrl").asText("");
        return url.isEmpty() ? "No instructions were provided for this recipe."
                : "Full instructions are on the original site: " + url;
    }

    private static String formatAmount(JsonNode ing) {
        JsonNode metric = ing.path("measures").path("metric");
        double amount = metric.isMissingNode() ? ing.path("amount").asDouble() : metric.path("amount").asDouble();
        String unit = metric.isMissingNode() ? ing.path("unit").asText("") : metric.path("unitShort").asText("");
        if (amount <= 0) {
            return null;
        }
        String num = amount == Math.rint(amount) ? String.valueOf((long) amount) : String.valueOf(round1(amount));
        return truncate((num + " " + unit).trim(), 60);
    }

    static String stripHtml(String html) {
        String text = html.replaceAll("(?i)<br\\s*/?>|</p>|</li>", "\n").replaceAll("<[^>]+>", "");
        return HtmlUtils.htmlUnescape(text).replaceAll("[ \\t]+", " ").replaceAll("\\n\\s*\\n+", "\n").trim();
    }

    private static String truncate(String s, int max) {
        if (s == null || s.length() <= max) {
            return s;
        }
        return s.substring(0, max - 1).trim() + "…";
    }

    private static Integer positiveOrNull(int v) {
        return v > 0 ? v : null;
    }

    private static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
