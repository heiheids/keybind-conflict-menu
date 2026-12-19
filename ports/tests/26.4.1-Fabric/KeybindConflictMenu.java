package com.heishan.keybindconflict;
import com.heishan.keybindconflict.client.KeyConflictController;
import com.heishan.keybindconflict.config.ConfigStore;
import com.heishan.keybindconflict.lang.Localization;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
public final class KeybindConflictMenu implements ClientModInitializer {
    public static final String MOD_ID = "keybindconflictmenu";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);
    public void onInitializeClient() {
        ConfigStore.load(); ClientTickEvents.END_CLIENT_TICK.register(com.heishan.keybindconflict.client.Smoke::tick);
        Localization.load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> KeyConflictController.onClientTick());
        LOG.info("[{}] client initialized", MOD_ID);
    }
}
