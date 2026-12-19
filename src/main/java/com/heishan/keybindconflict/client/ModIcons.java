package com.heishan.keybindconflict.client;

import com.heishan.keybindconflict.KeybindConflictMenu;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import java.util.HashMap;
import java.util.Map;

/** Menu-local textures: no file access in the render loop. */
final class ModIcons {
    private record Logo(Identifier id, int w, int h) {}
    private final Map<String, Logo> logos = new HashMap<>();
    private final Map<String, String> names = new HashMap<>();

    static String owner(KeyMapping mapping) {
        String namespace = mapping.getCategory().id().getNamespace();
        var mods = ModList.get();
        if (!namespace.equals("minecraft") && mods.isLoaded(namespace)) return namespace;
        String[] parts = mapping.getName().split("[.:]", 3);
        if (parts.length > 2 && mods.isLoaded(parts[1])) return parts[1];
        if (parts.length > 1 && mods.isLoaded(parts[0])) return parts[0];
        return namespace;
    }

    String name(String mod) { return names.getOrDefault(mod, mod); }

    void load(String mod) {
        if (names.containsKey(mod) || "minecraft".equals(mod)) return;
        names.put(mod, mod);
        try {
            var info = ModList.get().getModContainerById(mod).orElseThrow().getModInfo();
            names.put(mod, info.getDisplayName());
            var config = info.getConfig();
            String path = config.<String>getConfigElement("iconFile")
                    .or(() -> config.getConfigElement("logoFile")).or(info::getLogoFile).orElse("");
            if (path.isBlank() || path.contains("..") || path.startsWith("/") || path.contains(":")) return;
            var jar = info.getOwningFile().getFile().getContents();
            try (var stream = jar.openFile(path); var image = NativeImage.read(stream)) {
                int w = image.getWidth(), h = image.getHeight();
                double scale = 16.0 / Math.max(w, h);
                var id = Identifier.fromNamespaceAndPath(KeybindConflictMenu.MOD_ID, "icons/" + mod);
                var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
                var texture = TextureResources.from2dImage(id::toString, image, sampler);
                Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(texture));
                logos.put(mod, new Logo(id, Math.max(1,(int)Math.round(w*scale)), Math.max(1,(int)Math.round(h*scale))));
                KeybindConflictMenu.LOG.debug("Menu icon {}: {}x{}", mod, w, h);
            }
        } catch (Exception ex) {
            KeybindConflictMenu.LOG.debug("Icon unavailable: {}", mod, ex);
        }
    }

    void draw(GuiGraphicsExtractor g, String mod, int x, int y) {
        var logo = logos.get(mod);
        if (logo == null) {
            g.fill(x,y,x+16,y+16, "minecraft".equals(mod) ? 0xff478748 : 0xff566987);
            for (int i=3;i<14;i+=4) g.fill(x+3,y+i,x+13,y+i+2,0xffeeeeee);
        } else {
            g.blit(GuiPipeline.TEXTURED, logo.id, x+(16-logo.w)/2, y+(16-logo.h)/2,
                    0f, 0f, logo.w, logo.h, logo.w, logo.h);
        }
    }

    void clear() {
        var manager = Minecraft.getInstance().getTextureManager();
        logos.values().forEach(logo -> manager.release(logo.id));
        logos.clear();
        names.clear();
    }
}