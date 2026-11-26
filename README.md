# Minecraft Fabric 模组合集

本仓库包含两个面向 Minecraft 1.20.1 的独立 Fabric 服务端模组：

| 模组 | 说明 |
| --- | --- |
| [IP 地区聊天](mods/regionlookupandip2region/README.md) | 玩家自愿开启后，在聊天消息中显示 IP 推算地区和服务器时间。 |
| [Oxycarbide Sidebar Bridge](mods/oxycarbide-sidebar-bridge/README.md) | 为 Styled Sidebars 注册 Oxycarbide 金币和称号占位符，并管理欢迎侧边栏切换。 |

## 开发环境

- JDK 17 或更高版本
- Minecraft 1.20.1
- Fabric Loader 和各模组所需依赖（详见各自的说明）

Gradle Wrapper 位于仓库根目录。可分别构建模组：

```powershell
.\gradlew.bat -p mods\regionlookupandip2region build
.\gradlew.bat -p mods\oxycarbide-sidebar-bridge build
```

构建产物分别位于各模组目录下的 `build/libs/`。

服务器配置示例含有特定服务器名称、菜单和玩法规则，不属于通用模组代码，未纳入公开项目；本地副本保存在 Git 忽略的 `.local/server-configs/`。
