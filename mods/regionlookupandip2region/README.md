# IP 地区聊天（Fabric 1.20.1）

玩家主动开启后，聊天会显示 IP 推算出的地区、服务器时间、玩家名和消息，例如：

```text
[北京 北京市 13:28] 玩家名: 这是一条消息
```

地区信息默认不公开；原始 IP 只在服务端用于查询，不会发送到聊天中。IP 地区数据只是近似定位，代理或加速器也可能导致查询到代理服务器所在地。

## 版本要求

- Minecraft：1.20.1
- Fabric Loader：0.19.5 或更高版本
- Fabric API：0.92.12+1.20.1
- Java：17 或更高版本

## 在 VS Code 中开发

1. 安装 JDK 17，并在 VS Code 中安装 Java 扩展（例如 Extension Pack for Java）。
2. 在 VS Code 中打开仓库根目录；Gradle Wrapper 位于该目录，模组的 `build.gradle` 位于 `mods/regionlookupandip2region/`。
3. 在 VS Code 终端运行构建：

   ```powershell
   .\gradlew.bat -p mods\regionlookupandip2region build
   ```

4. 构建成功后，模组文件位于：

   ```text
   mods/regionlookupandip2region/build/libs/regionlookupandip2region-1.0.1.jar
   ```

开发时可用以下命令启动 Minecraft 客户端或本地服务端：

```powershell
.\gradlew.bat -p mods\regionlookupandip2region runClient
.\gradlew.bat -p mods\regionlookupandip2region runServer
```

## 安装到服务端

1. 为 Minecraft 1.20.1 安装 Fabric Loader 0.19.5 或更高版本。
2. 将匹配 Minecraft 1.20.1 的 Fabric API 和 `regionlookupandip2region-1.0.1.jar` 放入服务端的 `mods` 文件夹。
3. 启动服务端。IPv4 和 IPv6 的 ip2region 数据库已打包在模组 JAR 内，无需另外复制。

这是服务端模组；玩家客户端不需要另外安装该模组。每名玩家可以单独决定是否公开自己的 IP 推算地区。

## 游戏内指令：开启和关闭地区聊天

进入已安装本模组的服务器后，按 `T` 打开聊天框，输入以下指令并按回车。指令必须由玩家在游戏内执行；不能在 VS Code 终端或服务端控制台执行。

### 开启

```text
/regionchat on
```

开启后，你之后发送的公开聊天会显示为：

```text
[地区 时间] 玩家名: 消息内容
```

例如：`[北京 北京市 13:28] 玩家名: 这是一条消息`。地区会对服务器中的其他玩家可见；原始 IP 不会显示。

### 关闭

```text
/regionchat off
```

关闭后，你之后发送的消息恢复为原版聊天格式。指令只改变执行者自己的设置，不会替其他玩家开启或关闭。

### 默认状态和重启

- 默认关闭；未执行开启指令的玩家使用原版聊天格式。
- 开启状态在当前服务端运行期间保留。服务端重启后会重置为关闭，需要重新执行 `/regionchat on`。
- 聊天时间使用服务端所在机器的本地时区。
- 如果地区显示为“未知”，或显示成代理/加速器所在地，通常是 IP 数据库无法识别该地址，或服务端获取到的是代理服务器 IP。
