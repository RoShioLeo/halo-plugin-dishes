# 站点菜谱

菜品、分类和做法保存在站点的 Halo 扩展数据里，图片使用站点附件。插件包不含示例菜单，也不会在启动、安装或升级时写入菜品。

## 在后厨管理分类

新建或编辑菜品时，选择一个主分类，按需勾选附加分类。将已勾选的附加分类设为主分类时，原主分类会转为附加分类。取消所有勾选并保存即可只保留主分类。

菜品列表先显示主分类，下方列出附加分类。每个分类单独统计，全部菜品按菜品 ID 去重。旧客户端保存时不传 `additionalCategoryIds` 会保留已有附加分类，传空数组则清空。

## 数据导入

管理员可以使用 Halo 扩展 API 导入。导入前请先读取现有分类和菜品，按站点情况分配未占用的正整数 ID。遇到同名菜品或 ID 冲突时先核对，避免重复创建。请先上传图片到站点附件，再写入对应的链接。

1. 将分类以 `DishCategory` 写入 `/apis/dishes.plugin.halo.run/v1alpha1/dishcategories`。分类的 `spec` 包含 `name`、唯一的 `slug` 和 `sortOrder`。
2. 将菜品以 `Dish` 写入 `/apis/dishes.plugin.halo.run/v1alpha1/dishes`。两类资源都使用 `apiVersion: dishes.plugin.halo.run/v1alpha1`，`metadata.name` 为 ID 的十进制字符串。
3. 每道菜只写一次。`spec.categoryId` 为主分类 ID，`spec.additionalCategoryIds` 是可选的其他分类 ID 数组。多个分类中的菜品共用同一个 ID 和点餐数量。迁站时同步替换主分类和附加分类的 ID。
4. `spec.imageUrl` 是列表图地址。`spec.recipeJson` 是可选的 JSON 字符串，最长 65536 字符。未提供做法时只显示菜名。保留原项目要求的许可和署名。
5. 在点餐目录核对数量、排序、分类和弹窗。日常调整菜名、库存和上下架状态仍在后厨完成。管理接口按菜品 ID 维护原来的做法，另行修改做法可使用 Halo 扩展 API，保留最新的资源版本和其他字段。

## 做法字段

以下对象序列化一次后作为 `recipeJson` 写入。

| 字段 | 内容 |
| --- | --- |
| ingredients、quantity、steps、tips | 分别是原料与工具、用量、步骤和提示的内容块数组。步骤必填，其他部分没有内容时传空数组。 |
| level | 可选，难度 1 至 5，独立于菜品推荐等级 |
| imageUrl | 可选，详情图的站内 /upload/ 路径或 HTTPS 链接 |
| source、sourceUrl | 可选，来源名称、HTTPS 原文链接 |

普通内容块使用 `{"type":"bullet","text":"原料名称"}`。类型可为 p、heading、bullet、code 或步骤序号字符串。表格用 `{"type":"table","rows":[["表头"],["内容"]]}`。内容按纯文本展示。

详情接口 `GET /plugins/dishes/public/recipe?dishId=数字ID` 沿用私厨的访问限制。列表只提供是否有做法的标识和分类信息。下架或无做法的菜品不提供详情。
