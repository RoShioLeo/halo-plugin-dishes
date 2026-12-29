package com.dishes.api;

import com.dishes.domain.DishesStore;
import com.dishes.domain.service.RecipeDocument;
import com.dishes.service.kitchen.KitchenIdentityService;
import com.dishes.service.kitchen.KitchenModels.Identity;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RecipeAdminControllerTest {
    private static final String URL = "/apis/plugins/dishes/admin/dishes/8/recipe";
    private final DishesStore store = mock(DishesStore.class);
    private final KitchenIdentityService identities = mock(KitchenIdentityService.class);
    private final WebTestClient api = WebTestClient.bindToController(new RecipeAdminController(store, identities)).build();

    private void viewer(boolean guest, boolean chef) {
        when(identities.resolve(any(), any())).thenReturn(new Identity("owner", "test", "", guest, chef, ""));
    }

    @Test
    void guestsAndOrdinaryMembersCannotReadOrWriteDrafts() {
        for (boolean guest : new boolean[]{true, false}) {
            viewer(guest, false);
            api.get().uri(URL).exchange().expectStatus().isForbidden();
            api.put().uri(URL).bodyValue(Map.of("version", "7")).exchange().expectStatus().isForbidden();
        }
        verifyNoInteractions(store);
    }

    @Test
    void chefGetsVersionAndCanSaveOnlyThisDish() {
        viewer(false, true);
        var version = "9007199254740993";
        var change = new RecipeDocument(version, Map.of("level", 2));
        when(store.recipeForEditing(8)).thenReturn(new RecipeDocument(version, null));
        when(store.saveRecipe(8, change)).thenReturn(new RecipeDocument("9007199254740994", change.recipe()));
        api.get().uri(URL).exchange().expectStatus().isOk().expectBody().jsonPath("$.data.version").isEqualTo(version);
        api.put().uri(URL).bodyValue(change).exchange().expectStatus().isOk().expectBody()
            .jsonPath("$.data.recipe.level").isEqualTo(2);
        verify(store).saveRecipe(8, change);
    }
}
