package com.heishan.keybindconflict.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import java.util.Arrays;
import java.util.function.BooleanSupplier;
import static com.mojang.blaze3d.platform.InputConstants.*;

/** Test the same set/click sequence as Minecraft, with two real actions on every key. */
final class InputSmoke {
    private static KeyMapping mapping(Minecraft mc, String name) {
        return Arrays.stream(mc.options.keyMappings).filter(m -> name.equals(m.getName())).findFirst().orElseThrow();
    }

    static void verify(Minecraft mc, Type keyboard, BooleanSupplier hasScreen) {
        KeyMapping first = mapping(mc, "key.betterbamboocane.open_settings");
        KeyMapping second = mapping(mc, "key.moreswitchtracker.open_settings");
        Key originalFirst = getKey(first.saveString());
        Key originalSecond = getKey(second.saveString());
        try {
            for (int button = 0; button < 8; button++) {
                check(hasScreen, first, second, Type.MOUSE.getOrCreate(MOUSE_BUTTON_LEFT + button));
            }
            for (int code : new int[]{KEY_W, KEY_A, KEY_S, KEY_D, KEY_LSHIFT, KEY_RSHIFT,
                    KEY_LCONTROL, KEY_RCONTROL, KEY_SPACE}) {
                check(hasScreen, first, second, keyboard.getOrCreate(code));
            }
            System.out.println("TEST PASS-THROUGH: 8 mouse buttons and 9 keyboard keys");
        } finally {
            first.setKey(originalFirst);
            second.setKey(originalSecond);
            KeyMapping.resetMapping();
        }
    }

    private static void check(BooleanSupplier hasScreen, KeyMapping first, KeyMapping second, Key key) {
        first.setKey(key);
        second.setKey(key);
        KeyMapping.resetMapping();
        if (KeyConflictController.handleKeyClick(key, true)) throw new AssertionError(key);
        KeyMapping.set(key, true);
        KeyMapping.click(key);
        if (hasScreen.getAsBoolean() || !first.isDown() || !second.isDown()
                || !first.consumeClick() || !second.consumeClick() || first.consumeClick() || second.consumeClick()) {
            throw new AssertionError("Intercepted or altered input: " + key);
        }
        KeyMapping.set(key, false);
        if (first.isDown() || second.isDown()) throw new AssertionError("Stuck key: " + key);
        KeyMapping.releaseAll();
    }
}
