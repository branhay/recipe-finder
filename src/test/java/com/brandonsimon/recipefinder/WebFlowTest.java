package com.brandonsimon.recipefinder;

import com.brandonsimon.recipefinder.model.Recipe;
import com.brandonsimon.recipefinder.repository.RecipeRepository;
import com.brandonsimon.recipefinder.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:webtest;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class WebFlowTest {

    @Autowired MockMvc mvc;
    @Autowired RecipeRepository recipeRepository;
    @Autowired UserRepository userRepository;

    @Test
    void homePageLoads() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("What's in your kitchen?")));
    }

    @Test
    void searchShowsRankedResults() throws Exception {
        mvc.perform(get("/search").param("ingredients", "egg, tomato, onion").param("category", "BREAKFAST"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Masala Omelette")))
                .andExpect(content().string(not(containsString("Egg Curry"))));
    }

    @Test
    void emptySearchRedirectsHome() throws Exception {
        mvc.perform(get("/search").param("ingredients", "  "))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void recipeDetailShowsNutrition() throws Exception {
        Long id = recipeRepository.findAll().stream()
                .filter(r -> r.getTitle().equals("Paneer Butter Masala"))
                .findFirst().orElseThrow().getId();
        mvc.perform(get("/recipes/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("kcal")))
                .andExpect(content().string(containsString("paneer")));
    }

    @Test
    void missingRecipeIs404() throws Exception {
        mvc.perform(get("/recipes/999999")).andExpect(status().isNotFound());
    }

    @Test
    void autocompleteApiReturnsJson() throws Exception {
        mvc.perform(get("/api/ingredients/autocomplete").param("q", "pan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasItem("paneer")));
    }

    @Test
    void contributingRequiresLogin() throws Exception {
        mvc.perform(get("/recipes/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void registerThenContributeEditAndDelete() throws Exception {
        // Register
        mvc.perform(post("/register").with(csrf())
                        .param("username", "brandon")
                        .param("email", "brandon@example.com")
                        .param("password", "supersecret1")
                        .param("confirmPassword", "supersecret1"))
                .andExpect(redirectedUrl("/login"));
        assertThat(userRepository.findByUsername("brandon")).isPresent();

        // Duplicate username is rejected
        mvc.perform(post("/register").with(csrf())
                        .param("username", "brandon")
                        .param("email", "other@example.com")
                        .param("password", "supersecret1")
                        .param("confirmPassword", "supersecret1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("already taken")));

        // Create a recipe
        MvcResult created = mvc.perform(post("/recipes/new").with(csrf()).with(user("brandon"))
                        .param("title", "Brandon's Maggi")
                        .param("instructions", "Boil water, add noodles and tastemaker, cook 2 minutes.")
                        .param("category", "DINNER")
                        .param("prepMinutes", "5")
                        .param("servings", "1")
                        .param("calories", "350")
                        .param("ingredientNames", "Instant Noodles", "Water", "")
                        .param("quantities", "1 pack", "1.5 cups", ""))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String location = created.getResponse().getRedirectedUrl();
        assertThat(location).startsWith("/recipes/");
        Long id = Long.valueOf(location.substring("/recipes/".length()));

        Recipe saved = recipeRepository.findDetailedById(id).orElseThrow();
        assertThat(saved.getIngredients()).hasSize(2);
        assertThat(saved.getIngredients().get(0).getIngredient().getName()).isEqualTo("instant noodle");

        // It is now searchable
        mvc.perform(get("/search").param("ingredients", "instant noodles"))
                .andExpect(content().string(containsString("Brandon&#39;s Maggi")));

        // Another user can't edit it
        mvc.perform(get("/recipes/" + id + "/edit").with(user("someoneelse")))
                .andExpect(status().isForbidden());

        // Validation: no ingredients
        mvc.perform(post("/recipes/" + id + "/edit").with(csrf()).with(user("brandon"))
                        .param("title", "Brandon's Maggi")
                        .param("instructions", "Same")
                        .param("category", "DINNER"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Add at least one ingredient")));

        // Owner can edit
        mvc.perform(post("/recipes/" + id + "/edit").with(csrf()).with(user("brandon"))
                        .param("title", "Masala Maggi")
                        .param("instructions", "Boil, add masala, serve.")
                        .param("category", "LUNCH")
                        .param("ingredientNames", "instant noodles", "onion")
                        .param("quantities", "1 pack", "1 small"))
                .andExpect(redirectedUrl("/recipes/" + id));
        assertThat(recipeRepository.findDetailedById(id).orElseThrow().getTitle()).isEqualTo("Masala Maggi");

        // Owner can delete
        mvc.perform(post("/recipes/" + id + "/delete").with(csrf()).with(user("brandon")))
                .andExpect(redirectedUrl("/my-recipes"));
        assertThat(recipeRepository.findById(id)).isEmpty();
    }

    @Test
    @WithMockUser(username = "nobody")
    void historyPageLoadsForLoggedInUser() throws Exception {
        mvc.perform(get("/history")).andExpect(status().isOk());
    }
}
