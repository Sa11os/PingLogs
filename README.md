# PingLogs

PingLogs 是面向 **Paper 26.3** 的 Minecraft 服务端插件。OP 或被授予权限的玩家，以及服务器控制台，可以输入 `/pingall` 查看当前所有在线玩家的延迟（ping）。

## 功能

- 列出当前所有在线玩家及其延迟（单位：毫秒）
- 显示在线人数和平均延迟
- 按延迟从低到高排序
- 用颜色区分网络质量：
  - 绿色：`0–79ms`（较低）
  - 黄色：`80–149ms`（中等）
  - 红色：`150ms` 及以上（较高）
- 没有在线玩家时提示：`当前没有在线玩家`
- 仅 OP、被授予 `pinglogs.pingall` 的玩家，以及控制台可以使用 `/pingall`
- 普通玩家无法在补全中看到该命令；若直接输入，会收到：`你没有权限使用 /pingall`

## 环境要求

- Paper 服务端 **26.3**
- Java **25**

## 安装

1. 下载 `PingLogs-1.0.0.jar`
2. 将 JAR 放入服务端的 `plugins/` 目录
3. 启动或重启 Paper 服务端
4. 控制台出现 `PingLogs 已启用` 即表示加载成功

## 命令

| 命令 | 说明 | 执行者 |
| --- | --- | --- |
| `/pingall` | 列出当前所有在线玩家的延迟 | OP 玩家、被授予权限的玩家、控制台 |

示例输出：

```text
======== PingLogs ========
在线玩家: 2  |  平均延迟: 106ms
------------------------------
Alex            32ms
Steve           180ms
==============================
```

## 权限

| 权限节点 | 默认值 | 说明 |
| --- | --- | --- |
| `pinglogs.pingall` | `op` | 允许使用 `/pingall` |

默认只有 OP 和控制台可以使用该命令。普通玩家默认没有权限。如需让指定玩家使用，可在权限插件中单独授予 `pinglogs.pingall`。

## 构建

本项目使用 Gradle、Java 25 和 Paper API `26.3.build.+`。

```bash
./gradlew build
```

构建成功后，插件 JAR 位于：

```text
build/libs/PingLogs-1.0.0.jar
```

运行测试：

```bash
./gradlew test
```

## GitHub Actions 自动构建与发布

仓库包含 `.github/workflows/build-and-release.yml`：

- 推送到 `main`、打开 Pull Request、推送 `v*` 标签，或手动运行 workflow 时，会自动用 Java 25 执行 `./gradlew build`，并上传 `PingLogs-*.jar`
- 推送版本标签后，会自动创建或更新 GitHub Release，附上构建好的 JAR，并生成 Release 说明

发布示例：

```bash
git tag v1.0.0
git push origin v1.0.0
```

也可以在 GitHub Actions 页面手动运行 **Build and Release**，并填写可选的 `release_tag`（例如 `v1.0.0`）来发布。

## 实现说明

- 插件描述文件使用稳定的 `plugin.yml`，并设置 `api-version: '26.3'`
- `/pingall` 通过 Paper 26.3 推荐的 `BasicCommand` / Brigadier 命令 API 注册，命令由 `LifecycleEvents.COMMANDS` 生命周期管理
- `canUse` 控制命令是否对发送者可见和可执行；`execute` 会再次检查权限，未授权时发送明确的拒绝消息
- 输出使用 Adventure `Component`，便于在游戏内显示颜色
