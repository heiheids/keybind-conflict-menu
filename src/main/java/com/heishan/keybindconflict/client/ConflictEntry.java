package com.heishan.keybindconflict.client;

import net.minecraft.client.KeyMapping;

/**
 * 冲突菜单中的一行：一个快捷键功能及其来源模组 id。
 */
public record ConflictEntry(KeyMapping mapping, String modId, String labelKey, Runnable action) {
    public ConflictEntry(KeyMapping mapping, String modId) {
        this(mapping, modId, null, null);
    }

    public ConflictEntry {
        if ((mapping == null) == (action == null) || (action != null && labelKey == null)) {
            throw new IllegalArgumentException();
        }
    }

    public boolean isVanilla() {
        return "minecraft".equals(modId);
    }
}
