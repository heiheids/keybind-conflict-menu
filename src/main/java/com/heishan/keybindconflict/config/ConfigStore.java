package com.heishan.keybindconflict.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.heishan.keybindconflict.KeybindConflictMenu;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 配置读取与持久化。配置文件位于 {@code config/keybindconflictmenu.json}。
 *
 * <p>每次打开冲突菜单前都会重新读取该文件，因此手动修改 language / enabled
 * 后无需重启游戏即可生效。读取或解析失败时回退到默认配置，绝不让配置问题拖崩游戏。</p>
 */
public final class ConfigStore {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModConfig current = ModConfig.defaults();

    private ConfigStore() {
    }

    public static ModConfig config() {
        return current;
    }

    public static Path configPath() {
        return FMLPaths.CONFIGDIR.get().resolve(KeybindConflictMenu.MOD_ID + ".json");
    }

    /** 读取配置；文件不存在则写入默认配置。 */
    public static void load() {
        try {
            Path path = configPath();
            if (!Files.exists(path)) {
                current = ModConfig.defaults();
                save();
                return;
            }
            String json = Files.readString(path, StandardCharsets.UTF_8);
            ModConfig parsed = GSON.fromJson(json, ModConfig.class);
            current = sanitize(parsed);
        } catch (Throwable t) {
            KeybindConflictMenu.LOG.warn("[{}] failed to load config, using defaults: {}",
                    KeybindConflictMenu.MOD_ID, t.toString());
            current = ModConfig.defaults();
        }
    }

    /** 重新读取磁盘配置（失败时保留当前配置）。 */
    public static void reload() {
        load();
    }

    public static void save() {
        try {
            Path path = configPath();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(current), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            KeybindConflictMenu.LOG.warn("[{}] failed to save config: {}",
                    KeybindConflictMenu.MOD_ID, t.toString());
        }
    }

    private static ModConfig sanitize(ModConfig parsed) {
        if (parsed == null) {
            return ModConfig.defaults();
        }
        if (parsed.language == null) {
            parsed.language = "auto";
        }
        return parsed;
    }
}
