package com.heishan.keybindconflict.config;

/**
 * 客户端配置数据模型，序列化为 config/keybindconflictmenu.json。
 *
 * <ul>
 *   <li>{@code enabled}：总开关；关闭后按键行为完全还原为原版。</li>
 *   <li>{@code includeVanilla}：冲突列表是否包含原版快捷键功能。</li>
 *   <li>{@code language}：{@code auto} 跟随游戏语言；也可手动填 {@code zh_cn} 或 {@code en_us}。</li>
 * </ul>
 */
public final class ModConfig {

    public boolean enabled = true;
    public boolean includeVanilla = true;
    public String language = "auto";

    public static ModConfig defaults() {
        return new ModConfig();
    }
}
