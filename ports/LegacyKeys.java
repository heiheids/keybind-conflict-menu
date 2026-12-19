package com.heishan.keybindconflict.mixin;

import com.heishan.keybindconflict.client.ConflictMenuScreen;
import com.heishan.keybindconflict.client.KeyConflictController;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.glfw.GLFW;

@Mixin(KeyboardHandler.class)
abstract class GlobalKeyMixin {
    @Inject(method="keyPress", at=@At("HEAD"), cancellable=true)
    private void conflict$early(long win, int key, int scan, int action, int mods, CallbackInfo ci) {
        var mc=Minecraft.getInstance();
        if (win!=mc.getWindow().getWindow() || action==GLFW.GLFW_RELEASE) return;
        if (mc.screen instanceof ConflictMenuScreen menu) {
            if (action==GLFW.GLFW_PRESS) menu.keyPressed(key,scan,mods);
            ci.cancel();
        } else if (mc.screen==null && action==GLFW.GLFW_PRESS &&
                  (mc.options.keyScreenshot.matches(key,scan) || mc.options.keyFullscreen.matches(key,scan)) &&
                  KeyConflictController.handleKeyClick(InputConstants.getKey(key,scan))) ci.cancel();
    }
}
