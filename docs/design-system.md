# 私厨主题适配

完整规则见[博客主题与界面规范](https://github.com/RoShioLeo/halo-theme-lemonglow/blob/main/docs/design-system.md)。工作区实施记录位于 `../../../docs/theme/plan.md`；本轮统一已于 2026-11-28 获得确认。本页记录私厨的适配关系。

## 通用图标

公开页使用本地 Lucide 1.96.0 图标，线宽 1.75，颜色跟随文字。导航 18px、常规操作 16px、辅助信息 14px。手机独立按钮保留至少 44px 的点击区域。

私厨使用镂空厨师帽，24 × 24 视图框、1.75 线宽。前台默认标识、浏览器图标、插件列表和工具页共用 `web-frontend/public/chef-hat.svg`。后台侧栏使用同轮廓的单色图标。站点自定义的私厨标识仅覆盖前台标题旁的默认图标。

## 角色映射

| 统一角色 | 主题变量 | 私厨现有入口 |
| --- | --- | --- |
| 页面与输入背景 | `--ls-paper` | `--ls-canvas`、`--ls-paper`、`--ls-field` |
| 辅助表层 | `--ls-surface` | `--ls-soft`、`--ls-rail` |
| 主要与辅助文字 | `--ls-ink`、`--ls-muted` | 同名变量及 `--k-subtle` |
| 分割线 | `--ls-faint` | `--ls-line`；须按语义映射 |
| 输入边框 | `--ls-control-border` | `--ls-input` |
| 品牌、链接与焦点 | `--ls-brand-accent`、`--ls-link`、`--ls-focus-ring` | `--ls-accent` 与相关强调状态 |
| 主按钮背景与悬停 | `--ls-primary-bg`、`--ls-primary-hover` | `--ls-action`、`--ls-action-hover` |
| 主按钮文字与图标 | `--ls-primary-ink` | `--ls-action-ink` |
| 品牌中文与英文 | `--ls-brand-name-weight`、`--ls-brand-eyebrow-weight` | 产品标题、品牌眉题和页面标题 |

主按钮、共享悬浮主操作和访问表单使用完整的背景、前景、悬停与禁用状态。旧 `--ls-faint` 的淡文字用途已迁到 `--k-subtle`；同名变量现在承担统一分割线角色。

## 页面与组件

保留菜单、菜品目录、共享点菜、抽屉和后厨的业务结构。公共导航、品牌、按钮、表单、提示和外观入口遵循主规范；手机公共样式采用 760px 断点，目录与抽屉的业务断点按内容保留。

公开前台通过 `web-frontend/src/styles/main.css` 与对应 Vue 组件接入。Console 页面通过 `ui/src/` 使用 Halo 组件，主题扩展只适配明确容器。

菜谱编辑器位于 `web-frontend/src/recipes/editor/`，前台沿用菜谱弹窗，Console 使用 Halo 的 VModal 和 VButton。两处共用做法、食材、小贴士和资料表单。窄屏只允许表格在内容区内横向滚动，保存按钮留在弹窗底部。

插件独立安装时具备完整默认颜色与品牌字重。`design/tokens.json` 是主题设计数据的同步快照，`design/generate.mjs` 生成公开页面与 Console 的 CSS；构建执行 `node design/generate.mjs --project kitchen --check`。工作区通过 `node scripts/sync-design-tokens.mjs` 同步三个仓库。

生成的 CSS 不手动修改。本轮保持 1.2.1，后续样式修改保持届时的语义版本，可用 build 提前上线，修正记录累计到下次正式 Release。
