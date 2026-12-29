package com.dishes.domain;

import com.dishes.domain.service.RecipeDocument;
import java.util.List;

public interface DishesStore {
    record Category(long id, String name, String slug, int sortOrder) {}
    record Dish(long id, long categoryId, String categoryName, String name, String imageUrl,
                int recommendationLevel, String description, boolean isAvailable, int sortOrder,
                List<String> tags, boolean soldOut, boolean hasRecipe, List<Category> additionalCategories) {
        public Dish(long id, long categoryId, String categoryName, String name, String imageUrl,
                    int recommendationLevel, String description, boolean isAvailable, int sortOrder,
                    List<String> tags, boolean soldOut) {
            this(id, categoryId, categoryName, name, imageUrl, recommendationLevel, description,
                isAvailable, sortOrder, tags, soldOut, false, List.of());
        }
    }

    List<Category> listCategories();
    Category createCategory(String name, String slug, int sortOrder);
    Category updateCategory(long id, String name, String slug, int sortOrder);
    boolean deleteCategory(long id);

    List<Dish> listDishes(Long categoryId);
    default String recipeJson(long dishId) { return null; }
    RecipeDocument recipeForEditing(long dishId);
    RecipeDocument saveRecipe(long dishId, RecipeDocument draft);
    Dish createDish(long categoryId, String name, String imageUrl, int recommendationLevel,
                    String description, boolean isAvailable, int sortOrder, List<String> tags,
                    boolean soldOut, List<Long> additionalCategoryIds);
    Dish updateDish(long id, long categoryId, String name, String imageUrl, int recommendationLevel,
                    String description, boolean isAvailable, int sortOrder, List<String> tags,
                    boolean soldOut, List<Long> additionalCategoryIds);
    boolean deleteDish(long id);
}
