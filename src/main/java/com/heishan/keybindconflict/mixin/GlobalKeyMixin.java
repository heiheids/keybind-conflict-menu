package com.heishan.keybindconflict.mixin;

import com.heishan.keybindconflict.client.ConflictMenuScreen;
import com.heishan.keybindconflict.client.KeyConflictController;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class GlobalKeyMixin {
    @Inject(method = "handleGlobalKeyPress", at = @At("HEAD"), cancellable = true)
    private void conflict$beforeGlobal(InputConstants.Key key, boolean ctrl,
                                       CallbackInfoReturnable<Boolean> result) {
        Minecraft mc = (Minecraft)(Object)this;
        if (mc.gui.screen() instanceof ConflictMenuScreen) {
            // 返回 false 让 KeyboardHandler 把确认键交给菜单，不能在此调用原版动作。
            result.setReturnValue(false);
            return;
        }
        var o = mc.options;
        if (mc.gui.screen() == null && !o.keyDebugModifier.isDown()
                && (o.keyFriends.matches(key) || o.keyScreenshot.matches(key) || o.keyFullscreen.matches(key))
                && KeyConflictController.handleKeyClick(key, ctrl)) {
            result.setReturnValue(true);
        }
    }
}