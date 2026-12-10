package com.brandonsimon.recipefinder.dto;

import java.util.List;

/** A search hit returned by the Spoonacular API that has not been imported into the local database yet. */
public record ExternalRecipeHit(long id, String title, String imageUrl,
                                int usedCount, int missedCount, List<String> missed) {
}
