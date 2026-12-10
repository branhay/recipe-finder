# 🍳 Recipe Finder

An ingredient-based recipe search web app. Enter the ingredients you have, pick a meal (breakfast, lunch or dinner), and get recipes ranked by how few extra ingredients you need.

Built with **Java 17, Spring Boot 3, Thymeleaf, Spring Data JPA, Spring Security and PostgreSQL**, with optional **Spoonacular API** integration for a much larger recipe catalogue.

## Features

- **Ingredient search.** Type ingredients as chips. Results show a match percentage plus "you have" and "you need" lists for every recipe.
- **Meal category filter** for breakfast, lunch or dinner.
- **Smart ingredient suggestions:**
  - Live autocomplete while typing.
  - "Goes well with" suggestions, based on which ingredients most often appear in the same recipes.
  - Fuzzy matching: plurals are normalized (`tomatoes` → `tomato`), and a general ingredient matches its variants (`rice` → `basmati rice`, `cooked rice`).
  - Pantry staples (salt, oil, water, sugar) are assumed to be at hand unless you turn that off.
- **Nutrition info.** Calories, protein, carbs and fat per serving, plus a calorie-split bar.
- **User accounts.** Sign up and log in with BCrypt-hashed passwords and CSRF protection.
- **Recipe contributions.** Logged-in users can add, edit and delete their own recipes. Ownership is enforced on the server.
- **Search history.** Each user's searches are saved and can be repeated in one click, deleted individually, or cleared.
- **Spoonacular integration (optional).** Adds online results under the local ones. An online recipe, with its nutrition, is imported into the database the first time someone opens it, so repeat views cost no API quota.
- **Responsive UI** with server-side rendered Thymeleaf views and plain HTML, CSS and JavaScript (no framework).

## Tech stack

| Layer    | Tech |
|----------|------|
| Backend  | Java 17, Spring Boot 3.3 (Web, Data JPA, Security, Validation) |
| Views    | Thymeleaf + thymeleaf-extras-springsecurity6, HTML/CSS/JavaScript |
| Database | PostgreSQL (production), H2 in-memory (local dev and tests) |
| External | Spoonacular Food API, called through Spring `RestClient` |
| Testing  | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test |

## Running locally

**Requirements:** Java 17+ and Maven 3.9+.

```bash
git clone https://github.com/branhay/recipe-finder.git
cd recipe-finder
mvn spring-boot:run
```

Open http://localhost:8080. The default profile uses an in-memory H2 database and seeds 24 starter recipes, so there is nothing else to set up.

### With PostgreSQL

```bash
docker compose up -d                                         # starts Postgres on :5432
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

Connection settings can be overridden with the `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` environment variables.

### With Spoonacular

Get a free API key at https://spoonacular.com/food-api, then copy `.env.example` to `.env` and add the key:

```
SPOONACULAR_API_KEY=your_key_here
```

`.env` is git-ignored, so the key never reaches GitHub. (Setting `SPOONACULAR_API_KEY` as an environment variable works too.) If the API is unreachable or the quota runs out, search falls back to local results.

Without a key, the app searches only its own database.

### Tests

```bash
mvn test
```

The 31 tests cover ingredient normalization, search ranking, category filtering, suggestions, and the full web flow: register → contribute → search → edit → delete, including access control.

## How the search works

1. Input is split on commas and newlines, then each ingredient is normalized (lowercased, singularized).
2. Each ingredient is expanded to its variants (`rice` also matches `basmati rice`).
3. A single grouped query counts how many of the user's ingredients each recipe uses:
   ```sql
   SELECT recipe_id, COUNT(DISTINCT ingredient_id) FROM recipe_ingredients
   JOIN ingredients ... WHERE name IN (:names) [AND category = :category]
   GROUP BY recipe_id ORDER BY 2 DESC
   ```
4. Results are ranked by **most matched ingredients**, then **fewest missing ingredients** (ignoring pantry staples), then title.

"Goes well with" suggestions use a self-join on `recipe_ingredients` to find the ingredients that share the most recipes with the ones entered.

## Data model

```
users ──< recipes ──< recipe_ingredients >── ingredients
  │
  └──< search_history
```

- `recipes`: title, description, instructions, category, prep time, servings, nutrition (calories/protein/carbs/fat), source (`LOCAL` or `SPOONACULAR`), author.
- `recipe_ingredients`: join table holding the quantity text ("2 cups").
- `ingredients`: unique, normalized names.
- `search_history`: per-user searches with category and result count.

## Project structure

```
src/main/java/com/brandonsimon/recipefinder
├── config/        Security config, starter-data seeder
├── controller/    MVC controllers + JSON ingredient API
├── dto/           Form objects and search result records
├── model/         JPA entities
├── repository/    Spring Data repositories (search queries live here)
└── service/       Search, recipes, users, history, Spoonacular client
src/main/resources
├── templates/     Thymeleaf views
└── static/        CSS and JavaScript
```

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET  | `/` | Home and search |
| GET  | `/search?ingredients=egg,tomato&category=BREAKFAST` | Results (bookmarkable) |
| GET  | `/recipes/{id}` | Recipe detail with nutrition |
| GET  | `/recipes/external/{spoonacularId}` | Import and open a Spoonacular recipe |
| GET/POST | `/recipes/new` | Contribute a recipe 🔒 |
| GET/POST | `/recipes/{id}/edit` | Edit your recipe 🔒 |
| POST | `/recipes/{id}/delete` | Delete your recipe 🔒 |
| GET  | `/my-recipes` | Your contributions 🔒 |
| GET  | `/history` | Your search history 🔒 |
| GET  | `/api/ingredients/autocomplete?q=tom` | Autocomplete (JSON) |
| GET  | `/api/ingredients/suggestions?have=egg,onion` | "Goes well with" suggestions (JSON) |

🔒 = requires login

## Author

**Brandon Simon** · B.E. Computer Science, New Horizon College of Engineering, Bengaluru
