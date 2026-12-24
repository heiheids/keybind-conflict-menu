package com.heishan.keybindconflict.client;

import com.heishan.keybindconflict.KeybindConflictMenu;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.lang.reflect.Method;
import java.util.List;

/** Only defer a real, currently held, single-key RELEASE binding. MaLiLib decides
 * whether it becomes a main-menu action or is consumed by a chord instead. */
public final class LitematicaBridge {
    public interface HookedCallback {}
    private static final String MOD = "litematica";
    private static final String API = "fi.dy.masa.malilib.hotkeys.";
    private static boolean enabled = FabricLoader.getInstance().isModLoaded(MOD)
            && FabricLoader.getInstance().isModLoaded("malilib");
    private static Binding binding;
    private static Press pending;

    private record Press(InputConstants.Key key, boolean ctrl, Object callback) {}
    private record Binding(Object bind, Method keys, Method held, Method settings,
                           Method activate, Method callback, Object release, Method run) {
        static Binding load() throws ReflectiveOperationException {
            Object option = Class.forName("fi.dy.masa.litematica.config.Hotkeys")
                    .getField("OPEN_GUI_MAIN_MENU").get(null);
            Object bind = option.getClass().getMethod("getKeybind").invoke(option);
            Class<?> type = bind.getClass();
            Class<?> action = Class.forName(API + "KeyAction");
            Method settings = type.getMethod("getSettings");
            return new Binding(bind, type.getMethod("getKeys"), type.getMethod("isKeybindHeld"),
                    settings, settings.getReturnType().getMethod("getActivateOn"), type.getMethod("getCallback"),
                    action.getField("RELEASE").get(null), Class.forName(API + "IHotkeyCallback")
                    .getMethod("onKeyAction", action, Class.forName(API + "IKeybind")));
        }
    }

    static boolean defer(InputConstants.Key key, boolean ctrl, List<ConflictEntry> entries) {
        if (!enabled || key.getType() != InputConstants.Type.KEYBOARD) return false;
        try {
            if (binding == null) binding = Binding.load();
            var b = binding;
            var keys = (List<?>) b.keys.invoke(b.bind);
            if (keys.size() != 1 || !Integer.valueOf(key.getValue()).equals(keys.getFirst())) return false;
            pending = null;
            if (!(boolean)b.held.invoke(b.bind) || b.activate.invoke(b.settings.invoke(b.bind)) != b.release)
                return false;
            Object callback = b.callback.invoke(b.bind);
            if (!(callback instanceof HookedCallback)) return false;
            entries.forEach(entry -> entry.mapping().setDown(false));
            pending = new Press(key, ctrl, callback);
            return true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            disable(e);
            return false;
        }
    }

    private static void disable(Throwable failure) {
        pending = null;
        enabled = false;
        KeybindConflictMenu.LOG.warn("Litematica hotkey API unavailable", failure);
    }

    // Exclusive chords consume the release without calling the main-menu callback.
    static void tick() {
        if (pending == null) return;
        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.player == null || mc.gui.screen() != null || !(boolean)binding.held.invoke(binding.bind)) {
                pending = null;
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            disable(e);
        }
    }

    public static boolean onAction(Object callback, Object action, Object keybind) {
        Press press = pending;
        var b = binding;
        if (press == null || callback != press.callback || keybind != b.bind || action != b.release) return false;
        pending = null; // Replay after selection must bypass this hook.
        return KeyConflictController.handleKeyClick(press.key, press.ctrl,
                new ConflictEntry(null, MOD, "keybindconflictmenu.litematicaMenu", () -> {
                    try {
                        b.run.invoke(callback, action, keybind);
                    } catch (ReflectiveOperationException e) {
                        KeybindConflictMenu.LOG.warn("Cannot deliver Litematica hotkey", e);
                    }
                }));
    }
}
