package com.dishes.domain.service;

import com.dishes.api.BusinessErrorCode;
import com.dishes.api.BusinessException;
import com.dishes.extension.Dish;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.util.List;
import java.util.Map;

/** Keep imported fields intact and keep Halo's long version out of JavaScript number conversion. */
public record RecipeDocument(String version, Map<String, Object> recipe) {
    private static final ObjectMapper JSON = new ObjectMapper()
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    public static RecipeDocument from(Dish dish) {
        var json = dish.getSpec().getRecipeJson();
        var version = dish.getMetadata().getVersion().toString();
        if (json == null || json.isBlank()) return new RecipeDocument(version, null);
        try {
            var body = JSON.readTree(json);
            checkStructure(body);
            return new RecipeDocument(version, JSON.convertValue(body, new TypeReference<>() {}));
        } catch (JsonProcessingException | BusinessException invalid) {
            throw bad("原菜谱格式异常，已保留原文，请先检查数据");
        }
    }

    public String encode() {
        JsonNode body = JSON.valueToTree(recipe);
        checkStructure(body);
        if (body.hasNonNull("level")) {
            var level = body.get("level");
            if (!level.isIntegralNumber() || !level.canConvertToInt() || level.intValue() < 1 || level.intValue() > 5)
                throw bad("菜谱难度应为 1 至 5");
        }
        if (body.hasNonNull("source") && !body.get("source").isTextual()) throw bad("来源应为文本");
        checkUrl(body.get("imageUrl"), true);
        checkUrl(body.get("sourceUrl"), false);
        var json = body.toString();
        if (json.length() > 65536) throw bad("菜谱超过 65536 字符，请精简后保存");
        return json;
    }

    private static void checkStructure(JsonNode body) {
        if (body == null || !body.isObject()) throw bad("缺少菜谱内容");
        boolean hasSteps = false;
        for (var key : List.of("ingredients", "quantity", "steps", "tips")) {
            var lines = body.path(key);
            if (!lines.isArray()) throw bad("菜谱分组格式不正确");
            for (var block : lines) {
                var type = block.path("type");
                if (!type.isTextual() || type.asText().isBlank()
                    || (block.hasNonNull("nested") && !block.get("nested").isBoolean())) throw bad("菜谱条目格式不正确");
                boolean content = false;
                if (block.hasNonNull("rows")) {
                    var rows = block.get("rows");
                    if (!rows.isArray() || rows.isEmpty()) throw bad("菜谱表格不能为空");
                    for (var row : rows) {
                        if (!row.isArray() || row.isEmpty()) throw bad("菜谱表格行格式不正确");
                        for (var cell : row) {
                            if (!cell.isTextual()) throw bad("表格内容应为文本");
                            content |= !cell.asText().isBlank();
                        }
                    }
                } else {
                    if (!block.path("text").isTextual() || "table".equals(type.asText())) throw bad("菜谱内容应为文本");
                    content = !block.get("text").asText().isBlank();
                }
                if ("steps".equals(key) && !"heading".equals(type.asText()) && content) hasSteps = true;
            }
        }
        if (!hasSteps) throw bad("请至少填写一个做法步骤");
    }

    private static void checkUrl(JsonNode node, boolean image) {
        if (node == null || node.isNull() || (node.isTextual() && node.asText().isEmpty())) return;
        if (node.isTextual()) {
            try {
                var uri = URI.create(node.asText());
                if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null) return;
                if (image && node.asText().startsWith("/upload/") && uri.normalize().getPath().startsWith("/upload/")) return;
            } catch (IllegalArgumentException ignored) {
                // Report the field instead of echoing a private URL.
            }
        }
        throw bad(image ? "详情图请使用站内 /upload/ 路径或 HTTPS 链接" : "原文请填写 HTTPS 链接");
    }

    private static BusinessException bad(String message) {
        return new BusinessException(BusinessErrorCode.BAD_REQUEST, message);
    }
}
