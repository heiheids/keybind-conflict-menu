# 快捷键冲突菜单 · Keybind Conflict Menu

[下载模组 / Download](https://github.com/heiheids/keybind-conflict-menu/releases/latest) · [作者：黑山大叔](https://space.bilibili.com/19428259) · [MIT](LICENSE) · [完整中英文程序说明 / Full Bilingual Guide](PROGRAM_GUIDE.md)

多个模组或原版功能绑定同一按键时，先弹出带图标的菜单，再执行你选中的功能。没有冲突的按键照常使用。

When multiple Minecraft or mod actions share a key, choose one from an icon menu. Non-conflicting keys work as usual.

## 安装 / Installation

从 Releases 选择与游戏版本和加载器一致的**一个**运行包放入客户端 `mods`，移除旧版再重启。Fabric 需要 Fabric API。不要把五个包一起装入同一实例。

Install **one** matching release JAR in the client's `mods` folder. Remove older versions and restart. Fabric builds require Fabric API.

| Minecraft | Loader tested / 测试环境 | Mod | Java |
| --- | --- | --- | --- |
| 1.21.1 | NeoForge 21.1.266 | 0.1.4 | 21 |
| 26.4 | NeoForge 26.4.0.0-beta | 0.1.4 | 25 |
| 26.4 | Fabric Loader 0.20.1 + API 0.169.2 | 0.1.4 | 25 |
| 26.4.1 | NeoForge 26.4.1.3-beta | 0.1.4 | 25 |
| 26.4.1 | Fabric Loader 0.20.1 + API 0.170.0 | 0.1.4 | 25 |

## 操作 / Controls

**0.1.4 全版本**：鼠标操作、W/A/S/D、左右 Shift、左右 Ctrl 和空格不会触发菜单。菜单打开后仍可滚轮选择、点击确认。仅 26.4.1 Fabric 额外支持 SwiftMap 和投影主菜单共用 M 时松键选择，M+C 仍打开投影设置。

**All 0.1.4 builds**: Mouse input, W/A/S/D, either Shift, either Ctrl and Space never open the chooser. Scrolling and clicking still work inside it. On 26.4.1 Fabric only, release M to choose between SwiftMap and Litematica; M+C still opens Litematica settings.

- 进入世界后按冲突键，滚轮或 ↑ ↓ 选择。按原键或 Enter 确认，也可直接左键点击。Esc 取消。
- In game, press a shared key. Scroll or use ↑ ↓, then press the same key or Enter. Left-click to run directly. Esc cancels.
- `config/keybindconflictmenu.json`: `enabled` 总开关 / enable menu, `includeVanilla` 包含原版 / include vanilla (both default to `true`), `language`: `auto`, `zh_cn`, `en_us`.

主要支持标准按键映射。直接监听原始输入、持续按住或仅在其他界面内生效的功能可能不兼容。好友功能取决于游戏版本与账号。缺少图标时显示占位标记。

Designed for standard key mappings. Raw input, held keys and screen-specific shortcuts may behave differently. Friends availability depends on the game version and account. Missing icons use a fallback marker.

## 构建 / Build

根工程为 26.4 NeoForge；其他版本用 Python 3.11+ 从共享源码和 `ports` 模板生成。设置匹配的 `JAVA_HOME`。首次构建需要网络。以下为 PowerShell 示例。

The root builds 26.4 NeoForge. For other targets, use Python 3.11+ to generate a standalone project from the shared source and `ports` templates. Set `JAVA_HOME` for the target. The first build needs network access.

```powershell
# 26.4 NeoForge
./gradlew.bat build
# Other targets: 1.21.1-NeoForge, 26.4-Fabric, 26.4.1-Fabric, 26.4.1-NeoForge
$target = '26.4.1-Fabric'
python -B tools/port.py $target
& "./$target/gradlew.bat" -p $target build
```

输出 / Output: `build/libs` in the selected project. After building all four ports, run `python -B tools/check_ports.py` to verify packaging. `ports/tests` contains development-only smoke tests for isolated worlds, not release code.

## 授权 / License

原创代码与资源采用 MIT 协议。Gradle Wrapper 保留其原始授权；本项目不分发游戏、其他模组或其图标。

Original code and assets are MIT licensed. Gradle Wrapper retains its [upstream license](licenses/Gradle-LICENSE.txt) and [notice](licenses/Gradle-NOTICE.txt). Minecraft, other mods and their icons are not bundled.
