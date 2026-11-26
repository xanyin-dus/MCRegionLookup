# Oxycarbide Sidebar Bridge

适用于 Minecraft 1.20.1 的独立 Fabric 服务端模组，为 Styled Sidebars 提供 Oxycarbide 金币和称号占位符，并在玩家加入时显示欢迎侧边栏。

## 依赖

- Fabric Loader 0.19.5 或更高版本
- Fabric API 0.92.12+1.20.1
- Oxycarbide 0.2.0
- Styled Sidebars 1.1.0

## 构建

在仓库根目录运行：

```powershell
.\gradlew.bat -p mods\oxycarbide-sidebar-bridge build
```

JAR 文件生成于：

```text
mods/oxycarbide-sidebar-bridge/build/libs/oxycarbide-sidebar-bridge-1.0.0.jar
```

## 安装和配置

将 JAR 放入服务端的 `mods` 文件夹，并安装上述依赖。此模组通过 Styled Sidebars 的 `/sidebar` 命令切换侧边栏：玩家加入时显示 `welcome` 样式，约 10 秒后切换至 `hub` 样式。

本仓库不包含 Styled Sidebars 样式或 Oxycarbide 菜单配置，因为现有配置包含特定服务器的名称、菜单和规则。请在服务器自己的 `config/styled-sidebars/` 中创建 `welcome` 和 `hub` 样式，并按需配置侧边栏。`hub` 样式可以使用以下占位符：

- `%oxycarbide:coins%`：玩家金币余额
- `%oxycarbide:title%`：玩家当前佩戴的称号；未佩戴时显示“未佩戴”

占位符需要玩家上下文。其他通用占位符由 Placeholder API 和 Styled Sidebars 提供。
