package com.heishan.keybindconflict.client;

import com.heishan.keybindconflict.KeybindConflictMenu;
import com.heishan.keybindconflict.config.ConfigStore;
import com.heishan.keybindconflict.lang.Localization;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 客户端引导：仅在物理客户端由主模组类调用。
 *
 * <p>快捷键拦截本身由 Mixin（{@code KeyMappingMixin}）完成；此处只做配置/语言初始化
 * 与客户端 tick 监听（用于复位补发按键的按下状态）。</p>
 */
public final class ClientSetup {

    private ClientSetup() {
    }

    public static void initialize(IEventBus modBus, ModContainer container) {
        ConfigStore.load();
        Localization.load();
        NeoForge.EVENT_BUS.addListener(ClientSetup::handleClientTick);
        KeybindConflictMenu.LOG.info("[{}] client initialized", KeybindConflictMenu.MOD_ID);
    }

    private static void handleClientTick(ClientTickEvent.Post event) {
        KeyConflictController.onClientTick();
    }
}
