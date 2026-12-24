package com.dishes.service;

import com.dishes.domain.DishesStore;
import com.dishes.api.BusinessErrorCode;
import com.dishes.api.BusinessException;
import com.dishes.domain.service.DishTags;
import com.dishes.service.publics.PublicAccessService;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PublicFacadeService {

    private final DishesStore store;
    private final PublicAccessService publicAccessService;

    public PublicFacadeService(DishesStore store, PublicAccessService publicAccessService) {
        this.store = store;
        this.publicAccessService = publicAccessService;
    }

    public Map<String, Object> dishes(Long categoryId, String token) {
        publicAccessService.ensureAccess(token);
        var all = store.listDishes(null);
        return Map.of("items", categoryId == null ? all : store.listDishes(categoryId),
            "tags", DishTags.suggestions(all), "categories", store.listCategories());
    }

    public String recipe(long dishId, String token) {
        publicAccessService.ensureAccess(token);
        var body = store.recipeJson(dishId);
        if (body == null || body.isBlank()) {
            throw new BusinessException(BusinessErrorCode.NOT_FOUND, "未找到菜谱");
        }
        return body;
    }

    public Map<String, Object> accessStatus(String token) {
        return publicAccessService.accessStatus(token);
    }

    public Map<String, Object> verifyPassword(String password) {
        return publicAccessService.verifyPassword(password);
    }
}

