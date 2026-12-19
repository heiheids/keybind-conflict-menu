package com.heishan.keybindconflict.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 暴露 {@link KeyMapping} 的 clickCount，用于只向被选中的功能补发一次点击。
 * 接口 Mixin 会被织入目标类，因此可以把 KeyMapping 实例强转为本接口。
 */
@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {

    @Accessor("clickCount")
    int getClickCount();

    @Accessor("clickCount")
    void setClickCount(int value);
}
