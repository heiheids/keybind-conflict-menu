package com.heishan.keybindconflict;

import com.heishan.keybindconflict.client.ClientSetup;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 公共入口：NeoForge 主模组类。
 *
 * <p>本模组的功能全部在客户端（快捷键拦截与选择菜单），客户端装配见
 * {@link ClientSetup}。作者：黑山大叔（Bilibili: https://space.bilibili.com/19428259，
 * GitHub: https://github.com/heiheids）。</p>
 */
@Mod(KeybindConflictMenu.MOD_ID)
public class KeybindConflictMenu {

    public static final String MOD_ID = "keybindconflictmenu";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    public KeybindConflictMenu(IEventBus modBus, ModContainer container) {
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ClientSetup.initialize(modBus, container);
        }
    }
}
