def legacy(n,s):
    s=s.replace('FMLEnvironment.getDist()', 'FMLEnvironment.dist').replace('mc.gui.screen()', 'mc.screen').replace('mc.setScreenAndShow(', 'mc.setScreen(')
    if n=='GlobalKeyMixin':return read(p/'LegacyKeys.java')
    if n=='TriggerPolicy':
        # GLFW reports named keys as KEYSYM; unrelated raw scancodes retain their own namespace.
        return s.replace('key.getType() != Type.KEYBOARD) return false;',
                         'key.getType() == Type.MOUSE) return false;\n        if (key.getType() != Type.KEYSYM) return true;')
    if n=='KeyConflictController':
        s=s.replace('import com.heishan.keybindconflict.mixin.GlobalKeys;','').replace('e.mapping().getCategory().id().toString()', 'e.mapping().getCategory()')
        s=section(s,'            if (mapping.getCategory() ==','            String modId =','')
        s=section(s,'            if (chosen == mc.options.keyFriends)', '            KeyMappingAccessor accessor', '''            if (chosen == mc.options.keyFullscreen) {
                mc.getWindow().toggleFullScreen();
                mc.options.fullscreen().set(mc.getWindow().isFullscreen());
                return;
            }
            if (chosen == mc.options.keyScreenshot) {
                net.minecraft.client.Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(),
                    msg -> mc.execute(() -> mc.gui.getChat().addMessage(msg)));
                return;
            }
''')
        s=section(s,'if (mapping != null && (mapping ==','result.add(mapping);','if (mapping != null && mapping.isActiveAndMatches(key)) {\n                    ')
    if n=='ConflictMenuScreen':
        s=s.replace('GuiGraphicsExtractor','GuiGraphics').replace('import net.minecraft.client.input.KeyEvent;', 'import org.lwjgl.glfw.GLFW;').replace('import net.minecraft.client.input.MouseButtonEvent;','')
        s=s.replace('extractRenderState(GuiGraphics gfx)', 'render(GuiGraphics gfx, int mx, int my, float partial)').replace('gfx.centeredText(', 'gfx.drawCenteredString(').replace('gfx.text(', 'gfx.drawString(').replace('gfx.textWithWordWrap(', 'gfx.drawWordWrap(')
        s=s.replace('entry.mapping().getCategory().label()', 'Component.translatable(entry.mapping().getCategory())')
        s=s.replace('keyPressed(KeyEvent event)','keyPressed(int key, int scan, int mods)').replace('if (event.repeat()) return true;', '').replace('event.isEscape()', 'key == GLFW.GLFW_KEY_ESCAPE').replace('InputConstants.getKey(event)', 'InputConstants.getKey(key, scan)').replace('event.isConfirmation()', 'key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER').replace('event.isUp()', 'key == GLFW.GLFW_KEY_UP').replace('event.isDown()', 'key == GLFW.GLFW_KEY_DOWN').replace('super.keyPressed(event)', 'super.keyPressed(key, scan, mods)')
        s=s.replace('MouseButtonEvent event, boolean doubleClick','double x, double y, int button').replace('event.isLeftMouse()', 'button == GLFW.GLFW_MOUSE_BUTTON_LEFT').replace('event.x(), event.y()', 'x, y').replace('super.mouseClicked(event, doubleClick)','super.mouseClicked(x, y, button)')
    if n=='ModIcons':
        s=s.replace('GuiGraphicsExtractor','GuiGraphics').replace('Identifier','ResourceLocation').replace('ExternalTextureProvider','DynamicTexture')
        s='\n'.join(l for l in s.splitlines() if not l.startswith(('import com.mojang.renderpearl','import net.minecraft.client.gui.GuiPipeline','import net.minecraft.client.renderer.texture.TextureResources','import com.mojang.blaze3d.systems.RenderSystem')))
        s=s.replace('String namespace = mapping.getCategory().id().getNamespace();','String namespace = "minecraft";')
        s=s.replace('return namespace;\n    }','for (String part : mapping.getCategory().split("[.:]")) {\n            if (mods.isLoaded(part)) return part;\n        }\n        return namespace;\n    }')
        s=section(s,'            var jar =','                int w =','''            var file = info.getOwningFile().getFile().findResource(path);
            try (var stream = java.nio.file.Files.newInputStream(file)) {
                var image = NativeImage.read(stream);
''')
        s=section(s,'                var sampler','                logos.put','''                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
''').replace('g.blit(GuiPipeline.TEXTURED, logo.id','g.blit(logo.id')
    return s
