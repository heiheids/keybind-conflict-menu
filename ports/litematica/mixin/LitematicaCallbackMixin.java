package com.heishan.keybindconflict.mixin;

import com.heishan.keybindconflict.client.LitematicaBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "fi.dy.masa.litematica.event.KeyCallbacks$KeyCallbackHotkeys", remap = false)
abstract class LitematicaCallbackMixin implements LitematicaBridge.HookedCallback {
    @Inject(method = "onKeyAction(Lfi/dy/masa/malilib/hotkeys/KeyAction;Lfi/dy/masa/malilib/hotkeys/IKeybind;)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void conflict$choose(@Coerce Object action, @Coerce Object bind, CallbackInfoReturnable<Boolean> result) {
        if (LitematicaBridge.onAction(this, action, bind)) result.setReturnValue(true);
    }
}
