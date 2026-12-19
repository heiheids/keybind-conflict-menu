package com.heishan.keybindconflict.client;

import net.minecraft.client.KeyMapping;

/**
 * 冲突菜单中的一行：一个快捷键功能及其来源模组 id。
 */
public record ConflictEntry(KeyMapping mapping, String modId) {

    public boolean isVanilla() {
        return "minecraft".equals(modId);
    }
}
