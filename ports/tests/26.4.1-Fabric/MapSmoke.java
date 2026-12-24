package com.heishan.keybindconflict.client;

import net.minecraft.client.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import static com.mojang.blaze3d.platform.InputConstants.*;

final class MapSmoke {
    static void input(int k, int action) throws Exception {
        var event = new KeyEvent(k, k, 0, false);
        Class.forName("fi.dy.masa.malilib.hotkeys.KeybindMulti")
                .getMethod("onKeyInputPre", KeyEvent.class, int.class).invoke(null, event, action);
        Smoke.mc.keyboardHandler.keyPress(Smoke.mc.getWindow().handle(), action, event);
    }
    static void tap() throws Exception {
        input(KEY_M, PRESS);
        if (Smoke.mc.gui.screen()!=null || KeyMapping.get("key.swiftmap.world_map").consumeClick())
            throw new AssertionError("premature action");
        input(KEY_M, RELEASE);
        if (!(Smoke.mc.gui.screen() instanceof ConflictMenuScreen)) throw new AssertionError("missing chooser");
    }
    static void tick(Minecraft mc, Screen s) throws Exception {
        switch (Smoke.stage++) {
            case 20 -> input(KEY_M, PRESS);
            case 21 -> {
                if (s!=null) throw new AssertionError("action while M held");
                input(KEY_M, RELEASE);
                Smoke.icons(mc.gui.screen(),2); input(KEY_M,PRESS); input(KEY_M,RELEASE);
            }
            case 22 -> {
                if (!s.getClass().getName().endsWith(".WorldMapScreen")) throw new AssertionError();
                mc.setScreenAndShow(null); tap();
            }
            case 23 -> { s.mouseScrolled(0,0,0,-1); Smoke.key(KEY_RETURN); }
            case 24 -> {
                if (!s.getClass().getName().endsWith(".GuiMainMenu")) throw new AssertionError();
                mc.setScreenAndShow(null); tap();
            }
            case 25 -> Smoke.key(KEY_ESCAPE);
            case 26 -> {
                if (s!=null) throw new AssertionError();
                Smoke.bind("key.swiftmap.world_map",KEY_P); KeyMapping.resetMapping();
                input(KEY_M,PRESS); input(KEY_M,RELEASE);
            }
            case 27 -> {
                if (!s.getClass().getName().endsWith(".GuiMainMenu")) throw new AssertionError();
                Smoke.bind("key.swiftmap.world_map",KEY_M); KeyMapping.resetMapping();
                mc.setScreenAndShow(null);
                input(KEY_M,PRESS); input(KEY_C,PRESS); input(KEY_C,RELEASE); input(KEY_M,RELEASE);
            }
            case 28 -> {
                if (!s.getClass().getName().endsWith(".GuiConfigs")) throw new AssertionError();
                mc.setScreenAndShow(null); tap();
            }
            case 29 -> {
                if (!(s instanceof ConflictMenuScreen)) throw new AssertionError();
                Smoke.key(KEY_ESCAPE);
                System.out.println("TEST PASS"); mc.stop();
            }
        }
    }
}
