package com.heishan.keybindconflict.mixin;

import com.heishan.keybindconflict.client.ConflictMenuScreen;
import com.heishan.keybindconflict.client.KeyConflictController;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public interface GlobalKeys {
    @Invoker("toggleFriendsScreen") boolean conflict$friends();
    @Invoker("toggleFullscreen") void conflict$fullscreen();
}