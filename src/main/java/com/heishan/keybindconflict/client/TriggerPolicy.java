package com.heishan.keybindconflict.client;

import com.mojang.blaze3d.platform.InputConstants;
import static com.mojang.blaze3d.platform.InputConstants.*;

/** Shared by all loaders. Only the trigger itself is excluded, not held modifiers. */
final class TriggerPolicy {
    private TriggerPolicy() {}

    static boolean allows(InputConstants.Key key) {
        // Mouse buttons and keyboard scancodes can have the same numeric value.
        if (key == null || key.getType() != Type.KEYBOARD) return false;
        return switch (key.getValue()) {
            case KEY_W, KEY_A, KEY_S, KEY_D, KEY_SPACE,
                 KEY_LSHIFT, KEY_RSHIFT, KEY_LCONTROL, KEY_RCONTROL -> false;
            default -> true;
        };
    }
}
