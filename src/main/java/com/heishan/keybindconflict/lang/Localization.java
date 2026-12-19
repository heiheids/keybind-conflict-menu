package com.heishan.keybindconflict.lang;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.heishan.keybindconflict.KeybindConflictMenu;
import com.heishan.keybindconflict.config.ConfigStore;
import net.minecraft.client.Minecraft;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 模组界面多语言：内置 zh_cn / en_us 两份语言文件，默认跟随游戏语言（auto），
 * 也可通过配置手动指定。文本全部从语言文件读取，代码中不硬编码展示文字。
 */
public final class Localization {

    public static final String ZH_CN = "zh_cn";
    public static final String EN_US = "en_us";
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {
    }.getType();
    private static final Map<String, Map<String, String>> LANGUAGES = new HashMap<>();

    private Localization() {
    }

    /** 加载内置语言文件（幂等）。 */
    public static void load() {
        if (!LANGUAGES.isEmpty()) {
            return;
        }
        LANGUAGES.put(ZH_CN, read(ZH_CN));
        LANGUAGES.put(EN_US, read(EN_US));
    }

    /** 当前生效语言代码（zh_cn / en_us）。 */
    public static String currentLanguage() {
        load();
        String setting = ConfigStore.config().language;
        if (ZH_CN.equalsIgnoreCase(setting)) {
            return ZH_CN;
        }
        if (EN_US.equalsIgnoreCase(setting)) {
            return EN_US;
        }
        String selected = gameLanguage();
        return selected != null && selected.toLowerCase(Locale.ROOT).startsWith("zh") ? ZH_CN : EN_US;
    }

    /** 取一条翻译并用 String.format 填入参数。 */
    public static String tr(String key, Object... args) {
        load();
        Map<String, String> primary = LANGUAGES.getOrDefault(currentLanguage(), Map.of());
        String value = primary.get(key);
        if (value == null) {
            value = LANGUAGES.getOrDefault(EN_US, Map.of()).getOrDefault(key, key);
        }
        if (args == null || args.length == 0) {
            return value;
        }
        try {
            return String.format(Locale.ROOT, value, args);
        } catch (Throwable t) {
            return value;
        }
    }

    private static String gameLanguage() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getLanguageManager() == null) {
                return null;
            }
            return mc.getLanguageManager().getSelected();
        } catch (Throwable t) {
            return null;
        }
    }

    private static Map<String, String> read(String code) {
        String path = "/assets/" + KeybindConflictMenu.MOD_ID + "/lang/" + code + ".json";
        try (InputStream in = Localization.class.getResourceAsStream(path)) {
            if (in == null) {
                KeybindConflictMenu.LOG.warn("[{}] missing language resource {}", KeybindConflictMenu.MOD_ID, path);
                return Map.of();
            }
            Map<String, String> parsed = GSON.fromJson(
                    new InputStreamReader(in, StandardCharsets.UTF_8), MAP_TYPE);
            return parsed == null ? Map.of() : parsed;
        } catch (Throwable t) {
            KeybindConflictMenu.LOG.warn("[{}] failed to read language {}: {}",
                    KeybindConflictMenu.MOD_ID, code, t.toString());
            return Map.of();
        }
    }
}
