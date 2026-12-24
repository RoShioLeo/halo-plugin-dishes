package com.dishes.service;

import com.dishes.api.BusinessException;
import com.dishes.domain.DishesStore;
import com.dishes.domain.PersistentDishesStore;
import com.dishes.domain.finder.PersistentDishesFinder;
import com.dishes.extension.Dish;
import com.dishes.service.publics.PublicAccessService;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecipeAccessTest {
    private final PersistentDishesFinder finder = mock(PersistentDishesFinder.class);
    private final DishesStore store = new PersistentDishesStore(null, null, finder, null);
    private final PublicAccessService access = mock(PublicAccessService.class);
    private final PublicFacadeService api = new PublicFacadeService(store, access);

    @Test
    void emptyKitchenHasNoBuiltInRecipes() {
        when(finder.listDishes(null)).thenReturn(List.of());
        assertEquals(List.of(), api.dishes(null, null).get("items"));
        assertThrows(BusinessException.class, () -> api.recipe(1, null));
    }

    @Test
    void accessCheckPrecedesRecipeLookup() {
        doThrow(new IllegalStateException("denied")).when(access).ensureAccess("invalid");
        assertThrows(IllegalStateException.class, () -> api.recipe(8, "invalid"));
        verifyNoInteractions(finder);
    }

    @Test
    void recipeFollowsTheIdAndAvailabilityOfTheDish() {
        var dish = new Dish();
        var spec = new Dish.Spec();
        dish.setSpec(spec);
        when(finder.getDishExt(2)).thenReturn(dish);
        assertThrows(BusinessException.class, () -> api.recipe(2, null));
        spec.setRecipeJson("{\"steps\":[]}");
        spec.setName("renamed");
        assertEquals(spec.getRecipeJson(), api.recipe(2, null));
        spec.setIsAvailable(false);
        assertThrows(BusinessException.class, () -> api.recipe(2, null));
    }
}
