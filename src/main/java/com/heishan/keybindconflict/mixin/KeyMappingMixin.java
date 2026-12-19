package com.heishan.keybindconflict.mixin;

import com.heishan.keybindconflict.KeybindConflictMenu;
import com.heishan.keybindconflict.client.KeyConflictController;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 {@code KeyMapping.click(key)} 入口拦截（原版在无界面时按键流程的最后一步：
 * 先 set(key, true)，再 click(key)）。若同一键位绑定多个功能，则由控制器接管。
 */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {

    @Inject(method = "click", at = @At("HEAD"), cancellable = true)
    private static void keybindconflictmenu$interceptClick(InputConstants.Key key, CallbackInfo ci) {
        try {
            if (KeyConflictController.handleKeyClick(key)) {
                ci.cancel();
            }
        } catch (Throwable t) {
            KeybindConflictMenu.LOG.warn("[{}] failed to intercept key click: {}",
                    KeybindConflictMenu.MOD_ID, t.toString());
        }
    }
}
