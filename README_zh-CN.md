# MCAutoStop

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Fabric](https://img.shields.io/badge/Mod%20Loader-Fabric-blueviolet)](https://fabricmc.net)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.2-success)](https://minecraft.net)

**MCAutoStop** 是一个轻量的 Fabric 模组，当 Minecraft 服务器处于空闲状态（无玩家在线）超过设定时间后，自动关闭服务器，帮助节约服务器资源。

---

## 功能特性

- 🕒 **空闲自动关服** — 当检测到服务器无玩家在线且持续空闲达到设定延迟后，自动执行安全关闭
- 📢 **控制台倒计时输出** — 关服前向控制台输出剩余时间，支持常规输出间隔和最后阶段秒级输出
- ⏱ **自定义延迟** — 玩家可通过命令为关服增加额外延迟，OP 玩家拥有更高的延迟上限
- 📋 **状态查询** — 随时查看当前服务器在线人数、空闲状态和剩余关服时间
- ⚙️ **TOML 配置** — 所有参数通过 `config/autostop.toml` 配置文件管理，支持热重载
- 🌐 **多语言** — 内置简体中文和英文语言文件

---

## 推荐用法

velocity 和大厅服，搭配 [mcsmbridge](https://github.com/mcyouyou/mcsvrmp) 使用，效果更佳

---

## 命令

| 命令 | 权限 | 描述 |
|------|------|------|
| `/autostop delay <持续时间>` | 所有人 | 增加额外的空闲延迟（OP 上限 6h，普通玩家上限 1h） |
| `/autostop status` | 所有人 | 查看服务器空闲状态和关服倒计时 |
| `/autostop reload` | OP 仅限 | 重新加载配置文件 |

**持续时间格式**：`30s`（秒）、`5m`（分）、`2h`（时），也支持组合使用如 `1h30m`、`1m30s`。

---

## 工作原理

1. 模组初始化后创建一个后台检测线程，按 `check-interval-ms` 间隔轮询服务器玩家列表
2. 当有玩家在线时，持续刷新"最后活跃时间"并清零额外延迟
3. 当无玩家在线时，计算已空闲时间是否超过 `idle-delay-seconds + 额外延迟`
4. 距离关服剩余时间低于 `final-warning-seconds` 时，控制台输出切换为每秒提示
5. 空闲时间达到阈值后，执行 `ServerStopManager.shutdown()` 安全关闭服务器

> 玩家加入服务器时，额外延迟自动清零，确保每次都从头计算空闲时间。

---

## 构建

### 前置要求

- JDK 25+
- 网络连接以下载依赖

### 编译

```bash
./gradlew build
```

编译产物位于 `build/libs/` 目录下。

---

## 安装

1. 确保服务端已安装 [Fabric Loader](https://fabricmc.net/use/server/) ≥ 0.19.3
2. 将编译好的 JAR 放入服务端的 `mods/` 文件夹
3. 确保同时安装了 [Fabric API](https://modrinth.com/mod/fabric-api)
4. 启动服务器，模组会自动生成默认配置文件

---

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
