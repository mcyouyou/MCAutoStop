# MCAutoStop

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Fabric](https://img.shields.io/badge/Mod%20Loader-Fabric-blueviolet)](https://fabricmc.net)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.2-success)](https://minecraft.net)

**MCAutoStop** is a lightweight Fabric mod that automatically shuts down a Minecraft server when it remains idle (no players online) beyond a configurable timeout, helping to save server resources.

---

## Features

- 🕒 **Auto-shutdown on idle** — Automatically performs a safe shutdown when no players are online past the configured delay
- 📢 **Countdown broadcast** — Broadcasts remaining time to all online players before shutdown, with configurable intervals and per-second warnings in the final stage
- ⏱ **Custom delay** — Players can extend the idle delay via commands; OP players have a higher cap
- 📋 **Status query** — Check online player count, idle state, and remaining time anytime
- ⚙️ **TOML configuration** — All settings managed via `config/autostop.toml`, supports hot reload
- 🌐 **Multi-language** — Built-in Simplified Chinese and English language files

---

## Recommended Usage

Designed for Velocity proxy and lobby servers, works great with [mcsmbridge](https://github.com/mcyouyou/mcsvrmp).

---

## Commands

| Command | Permission | Description |
|---------|------------|-------------|
| `/autostop delay <duration>` | Everyone | Add extra idle delay (OP cap: 6h, non-OP cap: 1h) |
| `/autostop status` | Everyone | View server idle status and shutdown countdown |
| `/autostop reload` | OP only | Reload configuration file |

**Duration format**: `30s` (seconds), `5m` (minutes), `2h` (hours). Combined formats like `1h30m`, `1m30s` are also supported.

---

## How It Works

1. After initialization, the mod creates a background thread that polls the server player list at the configured `check-interval-ms` interval
2. When players are online, the "last active time" is continuously refreshed and extra delay is cleared
3. When no players are online, it calculates whether idle time exceeds `idle-delay-seconds + extra delay`
4. When remaining time drops below `final-warning-seconds`, the broadcast switches to per-second countdown
5. Once the idle threshold is reached, `ServerStopManager.shutdown()` safely stops the server

> Extra delay is automatically cleared when a player joins the server, ensuring idle time is always calculated from scratch.

---

## Building

### Prerequisites

- JDK 25+
- Internet connection for dependency downloads

### Compile

```bash
./gradlew build
```

The built JAR will be located in `build/libs/`.

---

## Installation

1. Make sure the server has [Fabric Loader](https://fabricmc.net/use/server/) ≥ 0.19.3 installed
2. Place the compiled JAR into the server's `mods/` folder
3. Ensure [Fabric API](https://modrinth.com/mod/fabric-api) is also installed
4. Start the server — the mod will automatically generate the default config file

---

## License

This project is open source under the [MIT License](LICENSE).

