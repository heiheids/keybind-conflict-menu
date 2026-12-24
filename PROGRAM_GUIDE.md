# 快捷键冲突菜单 · Keybind Conflict Menu — 程序说明 / Program Guide

[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

一个 Minecraft 客户端模组：当多个模组或原版功能共享同一个快捷键时，按下该键先弹出带图标的菜单，让你选择真正要执行的单个功能。

A client-side Minecraft mod: when several mods or vanilla actions share one key, pressing it opens an icon menu so you can pick exactly one action to run.

作者 / Author：黑山大叔 · [Bilibili](https://space.bilibili.com/19428259) · [GitHub](https://github.com/heiheids)

---

## 中文说明

### 1. 程序概述

Minecraft 中多个模组或原版功能可能绑定到同一个按键，原版会把这一次按键同时派发给所有绑定项，造成“按一次键唤起多个界面”或“只能看到其中一个”。本模组在按键分发阶段进行拦截：当同一按键存在两个及以上有效功能时，不直接触发任何功能，而是打开一个选择菜单；用户选中某一项后，只向该项补发一次按键事件，其它绑定项不会被触发。

模组只影响客户端输入，不修改世界数据，不需要服务端安装。没有冲突的按键保持原版行为。

### 2. 功能特性

- 检测同一快捷键下的所有有效功能（模组功能与原版功能均支持，可通过配置排除原版功能）。
- 冲突时弹出选择菜单，列出功能名称、所属分类/模组及左侧 16×16 图标。
- 模组图标自动读取该模组元数据中的 `iconFile`，兼容旧版 `logoFile`；无图标时显示通用占位标记，原版功能使用绿色标记。
- 操作方式：
  - 鼠标滚轮选择，或键盘 ↑ / ↓ 方向键；
  - 再次按下触发快捷键，或按 Enter 执行当前选中项；
  - 鼠标左键直接点击菜单项执行；
  - Esc 取消，不执行任何功能。
- 菜单打开期间忽略按键长按产生的重复事件，避免误触。
- 选中功能后只向该功能投递一次点击，并模拟短暂按下，兼容基于 `consumeClick()` 和 `isDown()` 的标准快捷键实现。
- 原版优先处理的全局快捷键（好友列表、全屏、截图）同样参与冲突判断，选中后直接调用对应原版动作。
- 菜单支持滚动与滚动条，条目较多时自动限制可见行数。
- 中英文界面，自动跟随游戏语言，也可在配置中手动切换。
- 配置文件每次打开菜单前重新读取，修改后无需重启。

### 3. 支持的版本

| Minecraft | 加载器 / 依赖 | 模组版本 | 必需的 Java |
|---|---|---|---|
| 1.21.1 | NeoForge 21.1.266 | 0.1.4 | 21 |
| 26.4 | NeoForge 26.4.0.0-beta | 0.1.4 | 25 |
| 26.4 | Fabric Loader 0.20.1 + Fabric API 0.169.2+26.4 | 0.1.4 | 25 |
| 26.4.1 | NeoForge 26.4.1.3-beta | 0.1.4 | 25 |
| 26.4.1 | Fabric Loader 0.20.1 + Fabric API 0.170.0+26.4.1 | 0.1.4 | 25 |

0.1.4 的所有版本都放行鼠标操作、W/A/S/D、左右 Shift、左右 Ctrl 和空格。它们即使冲突也不触发菜单；已打开的菜单仍支持滚轮和点击。

26.4.1 Fabric 的 0.1.3 版支持投影主菜单的单键松开操作。例如它和 SwiftMap 世界地图共用 M 时，轻按并松开 M 后选择；M+C 等组合键仍由 MaLiLib 处理。改键后按实际绑定识别，无需安装额外依赖。

每个游戏实例只需安装对应版本的一个模组 JAR。Fabric 版本需要同时安装 Fabric API。不要把多个版本的 JAR 放进同一个实例。

### 4. 安装

1. 从 [Releases](https://github.com/heiheids/keybind-conflict-menu/releases) 下载与游戏版本、加载器匹配的 JAR。
2. 关闭游戏，把 JAR 放入该实例的 `mods` 文件夹；若存在旧版本，先删除旧版本。
3. 启动游戏。Fabric 实例请确认已安装对应 26.4 / 26.4.1 的 Fabric API。

### 5. 使用方法

进入世界（无打开界面）后按下发生冲突的快捷键，即可看到选择菜单：

| 输入 | 作用 |
|---|---|
| 鼠标滚轮 | 上/下移动选择（循环） |
| ↑ / ↓ | 上/下移动选择（循环） |
| 触发快捷键 | 执行当前选中项 |
| Enter | 执行当前选中项 |
| 鼠标左键点击菜单项 | 直接执行被点击项 |
| Esc | 关闭菜单，不执行 |

选择后菜单关闭并执行对应功能；未选择任何项时不会触发任何功能。

### 6. 配置文件

位置：游戏实例的 `config/keybindconflictmenu.json`（首次启动自动生成默认配置）。

```json
{
  "enabled": true,
  "includeVanilla": true,
  "language": "auto"
}
```

| 字段 | 说明 |
|---|---|
| `enabled` | 总开关。`false` 时完全恢复原版按键行为。 |
| `includeVanilla` | 是否把 Minecraft 原版功能计入冲突列表。默认 `true`；设为 `false` 后只有模组功能互相冲突时才会弹出菜单。 |
| `language` | `auto`、`zh_cn`、`en_us`。`auto` 跟随游戏语言（中文环境用简体中文，其余用英文）。 |

配置文件损坏或无法读取时自动回退到默认值并记录日志。每次打开冲突菜单前会重新读取该文件。

### 7. 兼容性与限制

- 仅覆盖通过 Minecraft 标准 `KeyMapping` / `consumeClick()` / `isDown()` 机制处理的快捷键。
- 直接监听底层键盘/SDL 原始事件的模组，或只在某个界面内部消费按键的功能，可能无法被识别或接管。
- “按住触发”类功能在选中后统一模拟约 2 个客户端 tick 的按下状态；若某功能要求更长按住，可能不符合预期。
- 原版好友列表等社交功能能否打开取决于游戏版本、在线状态与账号模式；开发/离线环境可能拒绝打开，此时菜单会尽量给出提示。
- 调试类快捷键（F3 组合键）不列入冲突菜单。
- 图标读取失败、缺失或尺寸异常时使用通用占位标记，不影响菜单操作。

### 8. 架构与模块

核心逻辑在 `src/main/java/com/heishan/keybindconflict`：

| 文件 | 职责 |
|---|---|
| `KeybindConflictMenu.java` | 模组入口；客户端环境初始化。NeoForge 版注册模组事件，Fabric 版实现 `ClientModInitializer`。 |
| `client/ClientSetup.java` | 客户端初始化：加载配置与语言、注册客户端 tick 监听（Fabric 版由入口直接完成）。 |
| `client/KeyConflictController.java` | 核心控制器：收集同键位候选、过滤、打开菜单、关闭菜单并投递选中项、定时释放模拟按键。 |
| `client/ConflictEntry.java` | 菜单项数据：`KeyMapping` 与来源模组标识。 |
| `client/ConflictMenuScreen.java` | 选择菜单界面：布局、绘制、滚轮/键盘/鼠标交互与滚动条。 |
| `client/ModIcons.java` | 读取并缓存模组图标纹理，菜单关闭或重建时释放；图标加载失败时提供占位绘制。 |
| `config/ModConfig.java`、`config/ConfigStore.java` | 配置模型与 JSON 读写。 |
| `lang/Localization.java` | 读取内置 `zh_cn` / `en_us` 语言文件并根据配置或游戏语言选择文本。 |
| `mixin/KeyMappingMixin.java` | 注入 `KeyMapping.click(key)` 头部，在无界面按键分发处拦截冲突。 |
| `mixin/GlobalKeys.java`、`mixin/GlobalKeyMixin.java` | 26.4+ 在 `Minecraft.handleGlobalKeyPress` 入口处理好友、全屏、截图等全局快捷键冲突，并调用对应原版动作。 |
| `mixin/KeyMappingAccessor.java` | 访问 `KeyMapping.clickCount`，实现只向选中项补发一次点击。 |

多版本移植相关（`ports/` 与 `tools/`）：

- `ports/` 保存各目标版本的构建模板、适配代码和开发期测试源码；
- `tools/port.py` 从根工程源码与 `ports/` 模板生成独立的 `1.21.1-NeoForge`、`26.4-Fabric`、`26.4.1-Fabric`、`26.4.1-NeoForge` 工程；
- `tools/check_ports.py` 校验各发行 JAR 的元数据、语言键、Mixin 类和测试代码隔离情况。

输入与渲染代际差异：26.x 使用 SDL 输入与提取式菜单渲染（`Screen.extractRenderState(GuiGraphicsExtractor)`）；1.21.1 使用 GLFW 回调与 `GuiGraphics`（`render(GuiGraphics, int, int, float)`）。

### 9. 从源码构建

前置条件：

- 目标版本对应的 JDK：26.x 用 Java 25，1.21.1 用 Java 21（设置 `JAVA_HOME`）；
- Python 3.11+（生成多版本工程）；
- Windows 建议使用 PowerShell 7；首次构建需要网络下载 Gradle 与依赖。

26.4 NeoForge（根工程）：

```powershell
./gradlew.bat build
```

其它目标版本：

```powershell
$target = '26.4.1-Fabric'   # 可选：1.21.1-NeoForge、26.4-Fabric、26.4.1-Fabric、26.4.1-NeoForge
python -B tools/port.py $target
& "./$target/gradlew.bat" -p $target build
```

全部四个目标构建完成后可执行校验：

```powershell
python -B tools/check_ports.py
```

产物位于各目标工程的 `build/libs/`，命名规则为 `keybindconflictmenu-<加载器>-<Minecraft版本>-<模组版本>.jar`。生成的版本工程为独立 Gradle 工程，可单独构建；修改生成器模板后需重新生成。

### 10. 验证情况

各版本均通过离线编译构建；随后在各自独立的开发测试实例中，加载真实的「更好的竹子和甘蔗收割」与「更多开关追踪」模组，自动创建测试存档并模拟按键，验证了：

- 模组与模组、模组与原版功能冲突时弹出菜单；
- 两个模组图标加载成功；
- 再次按键、回车、鼠标点击分别打开对应的模组设置；
- 修改快捷键后重新识别冲突；
- Esc 取消、长按防重复、无冲突按键直接放行。

已知未覆盖：NeoForge 开发/离线环境下的在线好友界面；要求更长按住的功能；直接读取原始输入事件的模组；不同显示缩放与分辨率下的外观细节。

### 11. 许可证与作者

- 许可证：MIT（见 [LICENSE](LICENSE)）。
- 作者：黑山大叔 · 主页：<https://space.bilibili.com/19428259> · GitHub：<https://github.com/heiheids>。
- 本项目不包含 Minecraft、其他模组或其图标资源；Gradle Wrapper 保留其原始授权声明（见 `licenses/`）。

---

## English Guide

### 1. Overview

In Minecraft, several mods or vanilla actions may be bound to the same key. Vanilla dispatches that key press to every matching binding, so one key can open multiple screens or hide the action you wanted. This mod intercepts key dispatch: when two or more active actions share the pressed key, nothing is triggered immediately; a chooser menu opens instead. Once you pick an entry, only that action receives a synthetic activation; all other bindings stay untouched.

The mod only affects client input. It does not modify world data and does not need to be installed on a server. Keys without conflicts behave exactly like vanilla.

### 2. Features

- Detects all active actions bound to the same key (mod and vanilla actions; vanilla actions can be excluded by configuration).
- Opens a chooser menu showing each action name, its category/mod and a 16×16 icon on the left.
- Loads mod icons from mod metadata `iconFile` (and legacy `logoFile`); falls back to a generic marker when missing, with a green marker for vanilla actions.
- Controls:
  - Mouse wheel, or ↑ / ↓ arrow keys to select;
  - Press the triggering key again, or press Enter, to run the selected entry;
  - Left-click a menu item to run it directly;
  - Esc cancels without running anything.
- Ignores key repeat events while the menu is open to prevent accidental activation.
- After selection, delivers a single click only to the chosen `KeyMapping` and briefly simulates a press, supporting standard `consumeClick()` and `isDown()` implementations.
- Vanilla priority global shortcuts (Friends, fullscreen, screenshot) take part in conflict detection and are invoked directly when chosen.
- Scrollable list with a scrollbar; visible rows are capped on small screens.
- Chinese and English UI, automatically following the game language or switched in the config.
- Config is re-read before each menu open, so edits take effect without restarting.

### 3. Supported Versions

| Minecraft | Loader / Dependency | Mod Version | Required Java |
|---|---|---|---|
| 1.21.1 | NeoForge 21.1.266 | 0.1.4 | 21 |
| 26.4 | NeoForge 26.4.0.0-beta | 0.1.4 | 25 |
| 26.4 | Fabric Loader 0.20.1 + Fabric API 0.169.2+26.4 | 0.1.4 | 25 |
| 26.4.1 | NeoForge 26.4.1.3-beta | 0.1.4 | 25 |
| 26.4.1 | Fabric Loader 0.20.1 + Fabric API 0.170.0+26.4.1 | 0.1.4 | 25 |

All 0.1.4 builds pass through mouse input, W/A/S/D, either Shift, either Ctrl and Space. Even when shared, these inputs never open the chooser. Clicking and scrolling still work in an open menu.

Version 0.1.3 for 26.4.1 Fabric supports Litematica's single-key, release-triggered main menu. If SwiftMap shares M, tap and release M to choose. MaLiLib still handles chords such as M+C. The chooser respects rebinding and requires no additional dependencies.

Install exactly one matching JAR per game instance. Fabric builds also require Fabric API. Do not place several versions in the same instance.

### 4. Installation

1. Download the JAR matching your game version and loader from [Releases](https://github.com/heiheids/keybind-conflict-menu/releases).
2. Close the game, put the JAR into that instance's `mods` folder, and remove any older version first.
3. Start the game. For Fabric, make sure the matching 26.4 / 26.4.1 Fabric API is installed.

### 5. Usage

In game with no screen open, press a conflicting key to open the chooser:

| Input | Action |
|---|---|
| Mouse wheel | Move selection up/down (wraps) |
| ↑ / ↓ | Move selection up/down (wraps) |
| Trigger key | Run the selected entry |
| Enter | Run the selected entry |
| Left-click an item | Run the clicked entry directly |
| Esc | Close the menu without running anything |

After selection the menu closes and the chosen action runs. Cancelling runs nothing.

### 6. Configuration

Location: `config/keybindconflictmenu.json` in the game instance (defaults are created on first start).

```json
{
  "enabled": true,
  "includeVanilla": true,
  "language": "auto"
}
```

| Field | Description |
|---|---|
| `enabled` | Master switch. When `false`, vanilla key behavior is fully restored. |
| `includeVanilla` | Whether vanilla Minecraft actions count toward conflicts. Default `true`; when `false`, the menu opens only for mod-vs-mod conflicts. |
| `language` | `auto`, `zh_cn`, or `en_us`. `auto` follows the game language (Chinese for Chinese locales, English otherwise). |

If the file is corrupt or unreadable, defaults are used and a warning is logged. The config is re-read before each menu open.

### 7. Compatibility and Limitations

- Only covers keys handled through standard Minecraft `KeyMapping` / `consumeClick()` / `isDown()`.
- Mods that listen to raw keyboard/SDL events directly, or handle keys only inside a specific screen, may not be detected or intercepted.
- "Hold to activate" actions receive a simulated press of about 2 client ticks; actions requiring longer holds may not behave as expected.
- Availability of social features such as the Friends list depends on game version, online status and account mode; development/offline environments may refuse to open them, in which case the menu tries to show a notice.
- Debug shortcuts (F3 combinations) are not listed in the menu.
- Missing, unreadable or unusual-size icons use a generic placeholder and never block menu operation.

### 8. Architecture and Modules

Core code lives in `src/main/java/com/heishan/keybindconflict`:

| File | Responsibility |
|---|---|
| `KeybindConflictMenu.java` | Mod entry point; client initialization. NeoForge variant registers mod events, Fabric variant implements `ClientModInitializer`. |
| `client/ClientSetup.java` | Client setup: loads config and language files, registers the client tick listener (Fabric handles this in its entry point). |
| `client/KeyConflictController.java` | Core controller: collects candidates for a key, filters, opens the menu, closes it, delivers the chosen entry and releases the simulated press. |
| `client/ConflictEntry.java` | Menu entry data: the `KeyMapping` and its source mod id. |
| `client/ConflictMenuScreen.java` | Chooser screen: layout, drawing, wheel/keyboard/mouse handling and scrollbar. |
| `client/ModIcons.java` | Loads and caches mod icon textures, releases them on menu rebuild/close, draws a fallback marker on failure. |
| `config/ModConfig.java`, `config/ConfigStore.java` | Config model and JSON read/write. |
| `lang/Localization.java` | Loads bundled `zh_cn` / `en_us` language files and selects text from config or game language. |
| `mixin/KeyMappingMixin.java` | Injects at the head of `KeyMapping.click(key)` to intercept conflicts in the no-screen dispatch path. |
| `mixin/GlobalKeys.java`, `mixin/GlobalKeyMixin.java` | On 26.4+, intercepts Friends, fullscreen and screenshot global shortcuts at `Minecraft.handleGlobalKeyPress` and invokes the matching vanilla action. |
| `mixin/KeyMappingAccessor.java` | Accesses `KeyMapping.clickCount` so only the chosen mapping gets one synthetic click. |

Multi-version scaffolding (`ports/` and `tools/`):

- `ports/` holds per-target build templates, adapters and development smoke tests;
- `tools/port.py` generates standalone `1.21.1-NeoForge`, `26.4-Fabric`, `26.4.1-Fabric` and `26.4.1-NeoForge` projects from the root source and `ports/` templates;
- `tools/check_ports.py` verifies release JAR metadata, language keys, mixin classes and that test code is excluded.

Generation differences: 26.x uses SDL input and extraction-style menu rendering (`Screen.extractRenderState(GuiGraphicsExtractor)`); 1.21.1 uses GLFW callbacks and `GuiGraphics` (`render(GuiGraphics, int, int, float)`).

### 9. Building from Source

Prerequisites:

- JDK matching the target: Java 25 for 26.x, Java 21 for 1.21.1 (set `JAVA_HOME`);
- Python 3.11+ (to generate multi-version projects);
- PowerShell 7 recommended on Windows; the first build needs network access for Gradle and dependencies.

26.4 NeoForge (root project):

```powershell
./gradlew.bat build
```

Other targets:

```powershell
$target = '26.4.1-Fabric'   # one of: 1.21.1-NeoForge, 26.4-Fabric, 26.4.1-Fabric, 26.4.1-NeoForge
python -B tools/port.py $target
& "./$target/gradlew.bat" -p $target build
```

After all four targets are built, only run the validation script:

```powershell
python -B tools/check_ports.py
```

Artifacts are written to each project's `build/libs/` as `keybindconflictmenu-<loader>-<minecraft>-<modversion>.jar`. Generated target projects are standalone Gradle builds; after changing generator templates, regenerate them.

### 10. Verification

Every version compiles and builds offline, and was then tested in its own isolated development instance with the real "更好的竹子和甘蔗收割" and "更多开关追踪" mods. Automated test worlds simulated key presses and verified:

- conflict menu opens for mod-vs-mod and mod-vs-vanilla keys;
- both mod icons load;
- pressing the key again, pressing Enter and clicking each open the expected mod settings screen;
- rebinding updates conflict detection;
- Esc cancels, key repeat is ignored, and non-conflicting keys pass through normally.

Not covered: online Friends UI under NeoForge dev/offline environments; actions requiring longer holds; mods reading raw input events; visual details at other GUI scales and resolutions.

### 11. License and Author

- License: MIT (see [LICENSE](LICENSE)).
- Author: 黑山大叔 · Homepage: <https://space.bilibili.com/19428259> · GitHub: <https://github.com/heiheids>.
- This project does not include Minecraft, other mods or their icon assets. Gradle Wrapper keeps its upstream license notices (see `licenses/`).
