package com.brandonsimon.recipefinder.config;

import com.brandonsimon.recipefinder.model.MealCategory;
import com.brandonsimon.recipefinder.model.Nutrition;
import com.brandonsimon.recipefinder.model.Recipe;
import com.brandonsimon.recipefinder.repository.RecipeRepository;
import com.brandonsimon.recipefinder.service.IngredientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.brandonsimon.recipefinder.model.MealCategory.*;

/**
 * Loads a starter set of recipes into an empty database so the app is useful on first run.
 * Nutrition values are approximate, per serving. Disable with app.seed=false.
 */
@Component
@ConditionalOnProperty(name = "app.seed", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RecipeRepository recipeRepository;
    private final IngredientService ingredientService;

    public DataSeeder(RecipeRepository recipeRepository, IngredientService ingredientService) {
        this.recipeRepository = recipeRepository;
        this.ingredientService = ingredientService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (recipeRepository.count() > 0) {
            return;
        }

        // ---------- Breakfast ----------
        seed("Masala Omelette", BREAKFAST, 10, 1, 250, 14, 6, 18,
                "A fluffy Indian-style omelette with onion, tomato, green chilli and coriander.",
                """
                1. Beat the eggs with salt and turmeric.
                2. Stir in finely chopped onion, tomato, green chilli and coriander.
                3. Heat oil in a pan, pour in the mixture and spread it evenly.
                4. Cook on medium heat until the base sets, flip and cook 1 more minute.""",
                "2|egg", "1 small|onion", "1 small|tomato", "1|green chilli",
                "1 tbsp|coriander leaf", "1 pinch|turmeric", "1 tsp|oil", "to taste|salt");

        seed("Poha", BREAKFAST, 20, 2, 270, 6, 45, 8,
                "Flattened rice tempered with mustard seeds, curry leaves, peanuts and onion.",
                """
                1. Rinse the poha in a colander and let it soften for 5 minutes.
                2. Heat oil; add mustard seeds, curry leaves, green chilli and peanuts.
                3. Add onion and cook until soft, then turmeric and salt.
                4. Add the poha, mix gently, cover for 2 minutes.
                5. Finish with lemon juice and coriander.""",
                "2 cups|poha", "1|onion", "2 tbsp|peanut", "1 tsp|mustard seed", "8|curry leaf",
                "1|green chilli", "1/2 tsp|turmeric", "1/2|lemon", "2 tbsp|coriander leaf",
                "1 tbsp|oil", "to taste|salt");

        seed("Classic Pancakes", BREAKFAST, 20, 4, 230, 7, 32, 8,
                "Soft, fluffy pancakes from pantry basics.",
                """
                1. Whisk flour, sugar, baking powder and salt.
                2. In another bowl whisk milk, egg and melted butter.
                3. Combine wet and dry until just mixed (a few lumps are fine).
                4. Cook 1/4 cup portions on a buttered pan until bubbles form, flip, cook 1 minute.""",
                "1 1/2 cups|all-purpose flour", "1 cup|milk", "1|egg", "2 tbsp|butter",
                "1 tbsp|sugar", "2 tsp|baking powder", "1 pinch|salt");

        seed("Banana Oat Smoothie", BREAKFAST, 5, 1, 320, 12, 55, 7,
                "A filling smoothie with banana, oats, milk and honey.",
                """
                1. Add banana, oats, milk, yoghurt and honey to a blender.
                2. Blend until smooth. Add ice or more milk to adjust thickness.""",
                "1|banana", "3 tbsp|oats", "1 cup|milk", "2 tbsp|yogurt", "1 tsp|honey");

        seed("Avocado Toast with Egg", BREAKFAST, 10, 1, 380, 15, 30, 22,
                "Crushed avocado on toast topped with a fried egg and chilli flakes.",
                """
                1. Toast the bread.
                2. Mash avocado with lemon juice, salt and pepper.
                3. Fry the egg to your liking.
                4. Spread avocado on toast, top with the egg and chilli flakes.""",
                "2 slices|bread", "1/2|avocado", "1|egg", "1 tsp|lemon", "1 pinch|chilli flake",
                "to taste|salt", "to taste|black pepper");

        seed("Upma", BREAKFAST, 20, 2, 290, 7, 42, 10,
                "Savoury semolina porridge with vegetables, a South Indian staple.",
                """
                1. Dry roast the semolina until fragrant and set aside.
                2. Heat oil; add mustard seeds, urad dal, curry leaves, ginger and green chilli.
                3. Add onion, carrot and peas and cook 3 minutes.
                4. Pour in 2 cups water with salt and bring to a boil.
                5. Stream in the semolina while stirring, cover and cook 2 minutes.""",
                "1 cup|semolina", "1|onion", "1 small|carrot", "1/4 cup|green pea",
                "1 tsp|mustard seed", "1 tsp|urad dal", "8|curry leaf", "1 inch|ginger",
                "1|green chilli", "1 tbsp|oil", "2 cups|water", "to taste|salt");

        seed("Scrambled Eggs on Toast", BREAKFAST, 8, 1, 340, 18, 24, 19,
                "Soft, creamy scrambled eggs with butter and chives.",
                """
                1. Whisk eggs with milk, salt and pepper.
                2. Melt butter on low heat, add eggs and stir gently until just set.
                3. Serve on toast topped with chives.""",
                "3|egg", "2 tbsp|milk", "1 tbsp|butter", "2 slices|bread", "1 tbsp|chive",
                "to taste|salt", "to taste|black pepper");

        seed("Aloo Paratha", BREAKFAST, 40, 4, 310, 7, 45, 11,
                "Whole wheat flatbread stuffed with spiced mashed potato.",
                """
                1. Knead wheat flour, salt and water into a soft dough; rest 15 minutes.
                2. Mash boiled potatoes with green chilli, coriander, cumin, garam masala and salt.
                3. Roll a dough ball, place filling in the centre, seal and roll out gently.
                4. Cook on a hot tawa with ghee until golden spots appear on both sides.""",
                "2 cups|wheat flour", "3|potato", "1|green chilli", "2 tbsp|coriander leaf",
                "1 tsp|cumin seed", "1/2 tsp|garam masala", "2 tbsp|ghee", "as needed|water",
                "to taste|salt");

        // ---------- Lunch ----------
        seed("Dal Tadka", LUNCH, 35, 4, 220, 12, 30, 6,
                "Yellow lentils finished with a sizzling cumin, garlic and chilli tempering.",
                """
                1. Pressure cook toor dal with turmeric, salt and 3 cups water until soft.
                2. Heat ghee; add cumin seeds, garlic, dried red chilli and onion.
                3. Add tomato and cook until soft, then stir in the dal.
                4. Simmer 5 minutes and finish with coriander.""",
                "1 cup|toor dal", "1|onion", "1|tomato", "4 cloves|garlic", "1 tsp|cumin seed",
                "2|dried red chilli", "1/2 tsp|turmeric", "1 tbsp|ghee", "2 tbsp|coriander leaf",
                "3 cups|water", "to taste|salt");

        seed("Jeera Rice", LUNCH, 25, 3, 260, 5, 48, 5,
                "Basmati rice cooked with toasted cumin and ghee.",
                """
                1. Rinse and soak basmati rice for 20 minutes.
                2. Heat ghee, add cumin seeds and bay leaf until they crackle.
                3. Add drained rice, 2 cups water and salt.
                4. Cover and cook on low heat 12 minutes; rest 5 minutes and fluff.""",
                "1 cup|basmati rice", "1 tsp|cumin seed", "1|bay leaf", "1 tbsp|ghee",
                "2 cups|water", "to taste|salt");

        seed("Chickpea Salad", LUNCH, 10, 2, 300, 12, 38, 11,
                "Fresh salad of chickpeas, cucumber, tomato and onion with a lemon dressing.",
                """
                1. Drain and rinse the chickpeas.
                2. Dice cucumber, tomato and onion.
                3. Toss everything with lemon juice, olive oil, salt, pepper and coriander.""",
                "1 can|chickpea", "1|cucumber", "1|tomato", "1/2|onion", "1|lemon",
                "1 tbsp|olive oil", "2 tbsp|coriander leaf", "to taste|salt", "to taste|black pepper");

        seed("Veg Fried Rice", LUNCH, 20, 2, 380, 9, 62, 10,
                "Indo-Chinese fried rice with vegetables and soy sauce.",
                """
                1. Use cooked, cooled rice (day-old rice works best).
                2. Stir-fry garlic, then carrot, capsicum, cabbage and spring onion on high heat.
                3. Add the rice, soy sauce, vinegar and pepper and toss for 2 minutes.""",
                "2 cups|cooked rice", "1|carrot", "1|capsicum", "1 cup|cabbage", "2|spring onion",
                "3 cloves|garlic", "1 tbsp|soy sauce", "1 tsp|vinegar", "1 tbsp|oil",
                "to taste|black pepper", "to taste|salt");

        seed("Chicken Wrap", LUNCH, 25, 2, 450, 32, 40, 17,
                "Spiced grilled chicken with lettuce, onion and yoghurt sauce in a tortilla.",
                """
                1. Marinate chicken strips in yoghurt, chilli powder, garlic and salt for 15 minutes.
                2. Cook in a hot pan until charred and cooked through.
                3. Warm tortillas, fill with lettuce, onion, tomato and chicken.
                4. Drizzle with more yoghurt mixed with lemon juice and roll up.""",
                "250 g|chicken breast", "2|tortilla", "4 tbsp|yogurt", "1 tsp|chilli powder",
                "2 cloves|garlic", "1 cup|lettuce", "1/2|onion", "1|tomato", "1/2|lemon",
                "1 tbsp|oil", "to taste|salt");

        seed("Curd Rice", LUNCH, 15, 2, 280, 9, 44, 7,
                "Cooling South Indian rice mixed with yoghurt and a mustard tempering.",
                """
                1. Mash cooked rice slightly and mix with yoghurt, milk and salt.
                2. Heat oil; add mustard seeds, urad dal, curry leaves, ginger and green chilli.
                3. Pour the tempering over the rice and mix. Garnish with coriander.""",
                "2 cups|cooked rice", "1 cup|yogurt", "1/4 cup|milk", "1 tsp|mustard seed",
                "1 tsp|urad dal", "8|curry leaf", "1/2 inch|ginger", "1|green chilli",
                "1 tsp|oil", "to taste|salt");

        seed("Tomato Basil Pasta", LUNCH, 25, 2, 480, 15, 75, 13,
                "Spaghetti in a quick garlic, tomato and basil sauce.",
                """
                1. Boil the pasta in salted water until al dente.
                2. Cook garlic in olive oil for 1 minute, add chopped tomatoes and chilli flakes.
                3. Simmer 10 minutes, season, then toss with pasta and basil.
                4. Top with parmesan.""",
                "200 g|spaghetti", "4|tomato", "4 cloves|garlic", "2 tbsp|olive oil",
                "1 handful|basil", "1 pinch|chilli flake", "2 tbsp|parmesan", "to taste|salt");

        seed("Rajma Chawal", LUNCH, 60, 4, 420, 16, 70, 8,
                "Kidney beans in a spiced onion-tomato gravy, served with rice.",
                """
                1. Pressure cook soaked kidney beans with salt until soft.
                2. Sauté onion, ginger and garlic in oil until golden.
                3. Add tomato, chilli powder, coriander powder and garam masala; cook until oil separates.
                4. Add beans with their water and simmer 15 minutes. Serve over rice.""",
                "1 cup|kidney bean", "2|onion", "2|tomato", "1 inch|ginger", "4 cloves|garlic",
                "1 tsp|chilli powder", "1 tsp|coriander powder", "1/2 tsp|garam masala",
                "2 cups|cooked rice", "2 tbsp|oil", "to taste|salt");

        // ---------- Dinner ----------
        seed("Paneer Butter Masala", DINNER, 35, 3, 430, 18, 14, 34,
                "Paneer cubes in a rich, mildly sweet tomato-butter-cream gravy.",
                """
                1. Sauté onion, ginger, garlic and cashews in butter; add tomatoes and cook soft.
                2. Blend to a smooth purée and return to the pan.
                3. Add chilli powder, garam masala, sugar and salt and simmer 5 minutes.
                4. Stir in cream and paneer cubes, simmer 3 minutes and finish with kasuri methi.""",
                "250 g|paneer", "3|tomato", "1|onion", "1 inch|ginger", "4 cloves|garlic",
                "10|cashew", "2 tbsp|butter", "3 tbsp|cream", "1 tsp|chilli powder",
                "1/2 tsp|garam masala", "1 tsp|kasuri methi", "1 tsp|sugar", "to taste|salt");

        seed("Chicken Curry", DINNER, 50, 4, 380, 30, 10, 24,
                "Home-style chicken curry with onion, tomato and whole spices.",
                """
                1. Heat oil, add bay leaf, cinnamon and cloves.
                2. Add onion and cook until deep golden, then ginger-garlic paste.
                3. Add tomato, turmeric, chilli powder and coriander powder; cook until oil separates.
                4. Add chicken, salt and a cup of water; simmer covered 25 minutes.
                5. Finish with garam masala and coriander.""",
                "500 g|chicken", "2|onion", "2|tomato", "1 tbsp|ginger garlic paste",
                "1/2 tsp|turmeric", "1 tsp|chilli powder", "1 tsp|coriander powder",
                "1/2 tsp|garam masala", "1|bay leaf", "1 stick|cinnamon", "3|clove",
                "3 tbsp|oil", "2 tbsp|coriander leaf", "to taste|salt");

        seed("Vegetable Biryani", DINNER, 60, 4, 450, 10, 72, 14,
                "Layered basmati rice and spiced vegetables, cooked on dum.",
                """
                1. Par-boil soaked basmati rice with whole spices until 70% cooked; drain.
                2. Fry sliced onions until crisp; set half aside.
                3. Cook carrot, beans, peas and potato with yoghurt, ginger-garlic paste and biryani masala.
                4. Layer vegetables and rice, top with fried onion, mint and saffron milk.
                5. Cover tightly and cook on low heat 20 minutes.""",
                "2 cups|basmati rice", "1|carrot", "10|green bean", "1/2 cup|green pea", "1|potato",
                "2|onion", "1/2 cup|yogurt", "1 tbsp|ginger garlic paste", "2 tbsp|biryani masala",
                "1 handful|mint", "1 pinch|saffron", "3 tbsp|ghee", "to taste|salt");

        seed("Garlic Butter Prawns", DINNER, 15, 2, 320, 28, 4, 21,
                "Prawns tossed in garlic butter with lemon and parsley.",
                """
                1. Pat prawns dry and season with salt, pepper and chilli flakes.
                2. Melt butter, add garlic and cook 30 seconds.
                3. Add prawns and cook 1-2 minutes per side until pink.
                4. Finish with lemon juice and parsley.""",
                "300 g|prawn", "3 tbsp|butter", "5 cloves|garlic", "1/2|lemon",
                "2 tbsp|parsley", "1 pinch|chilli flake", "to taste|salt", "to taste|black pepper");

        seed("Palak Paneer", DINNER, 35, 3, 330, 17, 12, 24,
                "Paneer in a smooth, garlicky spinach gravy.",
                """
                1. Blanch spinach for 2 minutes, cool in cold water and blend to a purée.
                2. Heat ghee, add cumin, onion, ginger, garlic and green chilli; cook until soft.
                3. Add tomato and spices and cook 3 minutes.
                4. Stir in spinach purée and paneer; simmer 5 minutes and finish with cream.""",
                "250 g|paneer", "1 bunch|spinach", "1|onion", "1|tomato", "1 inch|ginger",
                "4 cloves|garlic", "1|green chilli", "1 tsp|cumin seed", "1/2 tsp|garam masala",
                "2 tbsp|cream", "1 tbsp|ghee", "to taste|salt");

        seed("Egg Curry", DINNER, 30, 3, 290, 14, 10, 21,
                "Boiled eggs in a spiced onion-tomato masala.",
                """
                1. Boil, peel and lightly score the eggs; fry them in a little oil with turmeric.
                2. In the same pan cook onion until golden, then ginger-garlic paste.
                3. Add tomato, chilli powder, coriander powder and salt and cook down.
                4. Add water, simmer 5 minutes, add eggs and garam masala and cook 5 more minutes.""",
                "6|egg", "2|onion", "2|tomato", "1 tbsp|ginger garlic paste", "1/2 tsp|turmeric",
                "1 tsp|chilli powder", "1 tsp|coriander powder", "1/2 tsp|garam masala",
                "2 tbsp|oil", "2 tbsp|coriander leaf", "to taste|salt");

        seed("Chicken Stir-Fry", DINNER, 25, 2, 410, 35, 22, 19,
                "Quick chicken and vegetable stir-fry in a soy-garlic sauce.",
                """
                1. Slice chicken thin and toss with soy sauce and cornflour.
                2. Stir-fry on high heat until browned; remove.
                3. Stir-fry garlic, ginger, capsicum, carrot and broccoli for 3 minutes.
                4. Return the chicken, add soy sauce, honey and a splash of water and toss until glossy.""",
                "300 g|chicken breast", "1|capsicum", "1|carrot", "1 cup|broccoli", "3 cloves|garlic",
                "1 inch|ginger", "2 tbsp|soy sauce", "1 tsp|honey", "1 tsp|cornflour", "1 tbsp|oil");

        seed("Mushroom Risotto", DINNER, 40, 3, 460, 12, 66, 16,
                "Creamy arborio rice with mushrooms, garlic and parmesan.",
                """
                1. Sauté mushrooms in butter until golden; set aside.
                2. Cook onion and garlic in olive oil, add arborio rice and toast 1 minute.
                3. Add hot stock one ladle at a time, stirring, for about 18 minutes.
                4. Stir in mushrooms, butter and parmesan; season and rest 2 minutes.""",
                "1 cup|arborio rice", "250 g|mushroom", "1|onion", "3 cloves|garlic",
                "4 cups|vegetable stock", "2 tbsp|butter", "1 tbsp|olive oil", "1/3 cup|parmesan",
                "to taste|salt", "to taste|black pepper");

        log.info("Seeded {} starter recipes", recipeRepository.count());
    }

    private void seed(String title, MealCategory category, int prepMinutes, int servings,
                      int calories, double protein, double carbs, double fat,
                      String description, String instructions, String... ingredients) {
        Recipe r = new Recipe();
        r.setTitle(title);
        r.setCategory(category);
        r.setPrepMinutes(prepMinutes);
        r.setServings(servings);
        r.setNutrition(new Nutrition(calories, protein, carbs, fat));
        r.setDescription(description);
        r.setInstructions(instructions.strip());
        for (String entry : ingredients) {
            String[] parts = entry.split("\\|", 2);
            r.addIngredient(ingredientService.getOrCreate(parts[1]), parts[0]);
        }
        recipeRepository.save(r);
    }
}
