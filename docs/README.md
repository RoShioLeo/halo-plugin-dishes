# 私厨源码与文档

安装、使用和构建命令见[项目 README](../README.md)，版本变化见[CHANGELOG](../CHANGELOG.md)。

| 目录 | 用途 |
| --- | --- |
| `src/main/java/` | Halo 插件、公开和后台接口、共享厨房业务与存储 |
| `src/main/resources/` | 插件元数据、模板和权限配置 |
| `src/test/` | Java 业务、接口与持久化测试 |
| `ui/src/` | Halo Console 中的菜品、后厨和设置页面 |
| `web-frontend/src/` | 公开菜单与共享点菜前台 |
| `ui/src/**/__tests__/`、`web-frontend/tests/` | 前端交互与渲染测试 |
| `third-party-licenses/` | 随包保留的依赖许可 |
| `build/`、`ui/build/`、`web-frontend/build/` | 构建产物，由 Git 忽略 |
| `workplace/` | Halo 开发实例数据，由 Git 忽略 |

- [共享厨房行为与接口契约](KITCHEN-REDESIGN-API.md)
- [主题规范与私厨适配](design-system.md)
- [上游原始说明](UPSTREAM_README.md)
- [来源与改造声明](../NOTICE.md)
- [第三方依赖声明](../THIRD_PARTY_NOTICES.md)

公开前台与 Console 前端随插件一起构建，入口各自独立。本站服务器和线上验收记录由站点工作区管理。
