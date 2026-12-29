package com.dishes.api;

import com.dishes.domain.DishesStore;
import com.dishes.domain.service.RecipeDocument;
import com.dishes.service.kitchen.KitchenIdentityService;
import java.security.Principal;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;

@RestController
@RequestMapping(path = "/apis/plugins/dishes/admin/dishes/{id}/recipe",
    produces = MediaType.APPLICATION_JSON_VALUE)
public class RecipeAdminController extends ApiExceptionHandler {
    private final DishesStore store;
    private final KitchenIdentityService identities;

    public RecipeAdminController(DishesStore store, KitchenIdentityService identities) {
        this.store = store;
        this.identities = identities;
    }

    @GetMapping
    public Envelope<RecipeDocument> read(@PathVariable("id") long id,
                                         Principal principal, ServerWebExchange exchange) {
        requireChef(principal, exchange);
        return Envelope.ok(store.recipeForEditing(id));
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Envelope<RecipeDocument> save(@PathVariable("id") long id, @RequestBody RecipeDocument body,
                                         Principal principal, ServerWebExchange exchange) {
        requireChef(principal, exchange);
        return Envelope.ok(store.saveRecipe(id, body));
    }

    private void requireChef(Principal principal, ServerWebExchange exchange) {
        var viewer = identities.resolve(principal, exchange);
        if (viewer.guest() || !viewer.canManage()) {
            throw new BusinessException(BusinessErrorCode.CHEF_REQUIRED, "仅主厨可以编辑菜谱");
        }
    }
}
