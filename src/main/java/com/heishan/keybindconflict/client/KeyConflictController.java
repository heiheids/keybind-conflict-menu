package com.heishan.keybindconflict.client;

import com.heishan.keybindconflict.KeybindConflictMenu;
import com.heishan.keybindconflict.config.ConfigStore;
import com.heishan.keybindconflict.config.ModConfig;
import com.heishan.keybindconflict.mixin.KeyMappingAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import com.heishan.keybindconflict.mixin.GlobalKeys;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 快捷键冲突的核心控制器：
 * <ol>
 *   <li>拦截 {@code KeyMapping.click(key)}（Mixin 调用），收集同键位功能；</li>
 *   <li>冲突（≥2 个功能）时打开选择菜单，否则放行原版行为；</li>
 *   <li>用户选定后，仅对该功能补发一次 click，并模拟按下 2 tick 后释放。</li>
 * </ol>
 */
public final class KeyConflictController {

    private static final int RELEASE_TICKS = 2;
    private static final List<PendingRelease> PENDING = new ArrayList<>();
    private static boolean lookupBroken;

    private KeyConflictController() {
    }

    /** 被 Mixin 拦截入口调用；返回 true 表示已接管本次按键（取消原版 click）。 */
    public static boolean handleKeyClick(InputConstants.Key key) {
        return handleKeyClick(key, false);
    }

    public static boolean handleKeyClick(InputConstants.Key key, boolean ctrl) {
        return handleKeyClick(key, ctrl, null);
    }

    static boolean handleKeyClick(InputConstants.Key key, boolean ctrl, ConflictEntry extra) {
        if (!TriggerPolicy.allows(key)) return false;
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.gui == null || mc.player == null || mc.level == null || key == null) {
                return false;
            }
            if (mc.gui.screen() != null) {
                return false;
            }
            ConfigStore.reload();
            ModConfig config = ConfigStore.config();
            if (!config.enabled) {
                return false;
            }
            List<ConflictEntry> entries = collect(key, config);
            if (entries.isEmpty()) return false;
            if (extra != null) entries.add(extra);
            if (entries.size() < 2) {
                return false;
            }
            for (ConflictEntry entry : entries) {
                if (entry.mapping() != null) entry.mapping().setDown(false);
            }
            Screen previous = mc.gui.screen();
            ConflictMenuScreen menu = new ConflictMenuScreen(key, entries, previous, ctrl);
            mc.setScreenAndShow(menu);
            KeybindConflictMenu.LOG.info("[{}] conflict menu opened for key {} with {} entries",
                    KeybindConflictMenu.MOD_ID, key.getName(), entries.size());
            return true;
        } catch (Throwable t) {
            KeybindConflictMenu.LOG.warn("[{}] failed to intercept key click: {}",
                    KeybindConflictMenu.MOD_ID, t.toString());
            return false;
        }
    }

    /** 收集与 key 绑定、且具有实际功能的所有快捷键项。 */
    static List<ConflictEntry> collect(InputConstants.Key key, ModConfig config) {
        List<KeyMapping> raw = lookupMappings(key);
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        List<ConflictEntry> out = new ArrayList<>();
        Map<KeyMapping, Boolean> seen = new IdentityHashMap<>();
        for (KeyMapping mapping : raw) {
            if (mapping == null || mapping.isUnbound() || seen.put(mapping, Boolean.TRUE) != null) {
                continue;
            }
            if (mapping.getCategory() == KeyMapping.Category.DEBUG) {
                continue;
            }
            String modId = modIdOf(mapping);
            boolean vanilla = "minecraft".equals(modId);
            if (vanilla && !config.includeVanilla) {
                continue;
            }
            out.add(new ConflictEntry(mapping, modId));
        }
        out.sort(Comparator
                .comparing((ConflictEntry e) -> e.mapping().getCategory().id().toString())
                .thenComparing(e -> e.mapping().getName()));
        return out;
    }

    /** 从分类命名空间推断来源模组；原版分类为 minecraft。 */
    private static String modIdOf(KeyMapping mapping) {
        try {
            return ModIcons.owner(mapping);
        } catch (Throwable t) {
            return "minecraft";
        }
    }

    /** 关闭菜单并（若有选定项）只对该项补发一次按键。 */
    public static void finish(ConflictMenuScreen menu, ConflictEntry entry) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) {
                return;
            }
            Screen previous = menu.previousScreen();
            mc.setScreenAndShow(previous);
            if (entry == null) return;
            if (entry.action() != null) {
                entry.action().run();
                return;
            }
            KeyMapping chosen = entry.mapping();
            if (chosen == mc.options.keyFriends) {
                boolean opened = ((GlobalKeys)(Object)mc).conflict$friends();
                KeybindConflictMenu.LOG.debug("Vanilla friends action accepted: {}", opened);
                if (!opened && mc.player != null) {
                    String text = com.heishan.keybindconflict.lang.Localization.tr("keybindconflictmenu.friendsUnavailable");
                    mc.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(text));
                }
                return;
            }
            if (chosen == mc.options.keyFullscreen) {
                ((GlobalKeys)(Object)mc).conflict$fullscreen();
                return;
            }
            if (chosen == mc.options.keyScreenshot) {
                net.minecraft.client.Screenshot.grab(mc, menu.controlDown);
                return;
            }
            KeyMappingAccessor accessor = (KeyMappingAccessor) chosen;
            accessor.setClickCount(accessor.getClickCount() + 1);
            chosen.setDown(true);
            PENDING.add(new PendingRelease(chosen, RELEASE_TICKS));
            KeybindConflictMenu.LOG.info("[{}] delivered keybind to {}",
                    KeybindConflictMenu.MOD_ID, chosen.getName());
        } catch (Throwable t) {
            KeybindConflictMenu.LOG.warn("[{}] failed to deliver chosen keybind: {}",
                    KeybindConflictMenu.MOD_ID, t.toString());
        }
    }

    /** 客户端每 tick 调用：到时把补发按键的 isDown 复位。 */
    public static void onClientTick() {
        if (PENDING.isEmpty()) {
            return;
        }
        try {
            Iterator<PendingRelease> iterator = PENDING.iterator();
            while (iterator.hasNext()) {
                PendingRelease release = iterator.next();
                release.ticksLeft--;
                if (release.ticksLeft <= 0) {
                    release.mapping.setDown(false);
                    iterator.remove();
                }
            }
        } catch (Throwable t) {
            PENDING.clear();
            KeybindConflictMenu.LOG.warn("[{}] failed to release synthetic key press: {}",
                    KeybindConflictMenu.MOD_ID, t.toString());
        }
    }

    /**
     * NeoForge 26.4 把原版静态 MAP 替换为 KeyMappingLookup；Options.keyMappings
     * 是当前客户端注册的全部映射数组，调用 matches(key)即可找出共享同一按键的功能。
     */
    private static List<KeyMapping> lookupMappings(InputConstants.Key key) {
        try {
            Minecraft mc = Minecraft.getInstance();
            List<KeyMapping> result = new ArrayList<>();
            // NeoForge 26.4 exposes the complete registered mapping array on Options.
            // Using matches(key) also preserves modifier-aware KeyMapping behavior.
            for (KeyMapping mapping : mc.options.keyMappings) {
                if (mapping != null && (mapping == mc.options.keyFriends || mapping == mc.options.keyScreenshot || mapping == mc.options.keyFullscreen ? mapping.matches(key) : mapping.isActiveAndMatches(key))) {
                    result.add(mapping);
                }
            }
            return result;
        } catch (Throwable t) {
            if (!lookupBroken) {
                lookupBroken = true;
                KeybindConflictMenu.LOG.warn("[{}] cannot inspect Options.keyMappings: {}",
                        KeybindConflictMenu.MOD_ID, t.toString());
            }
            return null;
        }
    }

    private static final class PendingRelease {
        private final KeyMapping mapping;
        private int ticksLeft;

        private PendingRelease(KeyMapping mapping, int ticksLeft) {
            this.mapping = mapping;
            this.ticksLeft = ticksLeft;
        }
    }
}
