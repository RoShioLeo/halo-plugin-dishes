package com.dishes.domain;

import com.dishes.api.BusinessErrorCode;
import com.dishes.api.BusinessException;
import com.dishes.domain.finder.PersistentDishesFinder;
import com.dishes.domain.service.RecipeDocument;
import com.dishes.extension.Dish;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import reactor.core.publisher.Mono;
import run.halo.app.extension.Metadata;
import run.halo.app.extension.ReactiveExtensionClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecipePersistenceTest {
    private final ReactiveExtensionClient client = mock(ReactiveExtensionClient.class);
    private final PersistentDishesFinder finder = mock(PersistentDishesFinder.class);
    private final PersistentDishesStore store = new PersistentDishesStore(client, null, finder, null);
    private final Dish dish = new Dish();
    private ObjectNode body;

    private RecipeDocument draft(String version, ObjectNode fields) {
        return new RecipeDocument(version, new ObjectMapper().convertValue(fields, new TypeReference<>() {}));
    }

    @BeforeEach
    void setup() throws Exception {
        var metadata = new Metadata();
        metadata.setVersion(6L);
        metadata.setName("8");
        dish.setMetadata(metadata);
        var spec = new Dish.Spec();
        spec.setName("测试");
        spec.setAdditionalCategoryIds(List.of(2L, 3L));
        spec.setIsAvailable(false);
        spec.setSoldOut(true);
        dish.setSpec(spec);
        when(finder.getDishExt(8)).thenReturn(dish);
        body = (ObjectNode) new ObjectMapper().readTree("""
            {"ingredients":[],"quantity":[{"type":"table","rows":[["原料","用量"],["盐","2g"]]}],
             "steps":[{"type":"heading","text":"准备"},{"type":"1","text":"洗净"},{"type":"bullet","text":"说明","nested":true}],
             "tips":[],"source":"test","sourceUrl":"https://example.com/path","imageUrl":"/upload/test.webp","future":true}
            """);
    }

    @Test
    void chefsCanEditHiddenDishesWithoutPublishingOrChangingTheOrderCatalogue() {
        assertNull(store.recipeForEditing(8).recipe());
        when(client.update(dish)).thenReturn(Mono.just(dish));
        var data = draft("6", body);
        var saved = store.saveRecipe(8, data);
        assertEquals(data, saved);
        assertEquals(data, store.recipeForEditing(8));
        assertNull(store.recipeJson(8));
        assertEquals(List.of(2L, 3L), dish.getSpec().getAdditionalCategoryIds());
        assertTrue(dish.getSpec().getSoldOut());
        assertEquals("测试", dish.getSpec().getName());
        dish.getSpec().setIsAvailable(true);
        assertEquals(body.toString(), store.recipeJson(8));
    }

    @Test
    void staleDataAndWriteRacesBothReportConflict() {
        assertEquals(BusinessErrorCode.CONFLICT, assertThrows(BusinessException.class, () ->
            store.saveRecipe(8, draft("5", body))).code());
        verifyNoInteractions(client);
        when(client.update(dish)).thenReturn(Mono.error(new OptimisticLockingFailureException("stale")));
        assertEquals(BusinessErrorCode.CONFLICT, assertThrows(BusinessException.class, () ->
            store.saveRecipe(8, draft("6", body))).code());
    }

    @Test
    void invalidContentCannotClearTheOldRecipe() {
        dish.getSpec().setRecipeJson(body.toString());
        var table = body.deepCopy();
        table.putArray("tips").addObject().put("type", "table").put("rows", "invalid");
        for (var invalid : List.of(table, body.deepCopy().put("level", 6),
                body.deepCopy().put("imageUrl", "//foreign.example/foo"),
                body.deepCopy().put("sourceUrl", "javascript:alert(1)"),
                body.deepCopy().put("source", "a".repeat(65536)),
                body.deepCopy().put("steps", false))) {
            assertThrows(BusinessException.class, () -> store.saveRecipe(8, draft("6", invalid)));
        }
        var noStep = body.deepCopy();
        noStep.putArray("steps").addObject().put("type", "heading").put("text", "只有标题");
        assertThrows(BusinessException.class, () -> store.saveRecipe(8, draft("6", noStep)));
        assertThrows(BusinessException.class, () -> store.saveRecipe(8, new RecipeDocument("6", null)));
        assertEquals(body.toString(), dish.getSpec().getRecipeJson());
        verifyNoInteractions(client);
    }

    @Test
    void unreadableAndMissingDishesDoNotStartANewRecipe() {
        dish.getSpec().setRecipeJson("{invalid");
        assertThrows(BusinessException.class, () -> store.recipeForEditing(8));
        assertEquals(BusinessErrorCode.NOT_FOUND, assertThrows(BusinessException.class, () ->
            store.recipeForEditing(99)).code());
        verifyNoInteractions(client);
    }
}
