package com.heishan.keybindconflict.client;

import com.heishan.keybindconflict.KeybindConflictMenu;
import com.heishan.keybindconflict.lang.Localization;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * 冲突选择菜单（26.4 提取式渲染：extractRenderState(GuiGraphicsExtractor)）。
 *
 * <p>交互：滚轮（或上下方向键）选择；回车 / 再次按下触发快捷键执行当前项；
 * 鼠标左键点击菜单项直接执行该项；ESC 取消。</p>
 */
public final class ConflictMenuScreen extends Screen {

    private static final int ROW_HEIGHT = 24;
    private static final int HEADER_HEIGHT = 40;
    private static final int FOOTER_HEIGHT = 34;
    private static final int MAX_VISIBLE_ROWS = 9;
    private final ModIcons icons = new ModIcons();
    final boolean controlDown;
    private static final int MAX_PANEL_WIDTH = 380;

    private final InputConstants.Key triggerKey;
    private final List<ConflictEntry> entries;
    private final Screen previous;
    private boolean finished;

    private int selectedIndex;
    private int scrollOffset;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int listLeft;
    private int listTop;
    private int listWidth;
    private int visibleRows;
    private int hintY;

    public ConflictMenuScreen(InputConstants.Key triggerKey, List<ConflictEntry> entries, Screen previous, boolean ctrl) {
        super(Component.literal(Localization.tr("keybindconflictmenu.title")));
        this.triggerKey = triggerKey;
        this.entries = entries;
        this.previous = previous;
        this.controlDown = ctrl;
    }

    public Screen previousScreen() {
        return previous;
    }

    @Override
    public void removed() {
        icons.clear();
        super.removed();
    }

    @Override
    protected void init() {
        icons.clear();
        entries.forEach(entry -> icons.load(entry.modId()));
        panelWidth = Math.min(this.width - 16, MAX_PANEL_WIDTH);
        listWidth = panelWidth - 16;
        int maxRowsByHeight = Math.max(1, (this.height - 24 - HEADER_HEIGHT - FOOTER_HEIGHT) / ROW_HEIGHT);
        visibleRows = Math.min(entries.size(), Math.min(MAX_VISIBLE_ROWS, maxRowsByHeight));
        panelHeight = HEADER_HEIGHT + visibleRows * ROW_HEIGHT + 6 + FOOTER_HEIGHT;
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = Math.max(8, (this.height - panelHeight) / 2);
        listLeft = panelLeft + 8;
        listTop = panelTop + HEADER_HEIGHT;
        hintY = listTop + visibleRows * ROW_HEIGHT + 4;
        if (selectedIndex >= entries.size()) {
            selectedIndex = 0;
        }
        clampScroll();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx) {
        gfx.fill(0, 0, this.width, this.height, 0x99000000);
        gfx.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, 0xFF000000);
        gfx.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xEE1E1E1E);
        gfx.centeredText(this.font, this.title, this.width / 2, panelTop + 8, 0xFFFFFFFF);

        String keyName = triggerKey.getDisplayName().getString();
        Component subtitle = Component.literal(Localization.tr("keybindconflictmenu.subtitle", keyName));
        gfx.centeredText(this.font, subtitle, this.width / 2, panelTop + 22, 0xFFB8B8B8);

        for (int row = 0; row < visibleRows; row++) {
            int index = scrollOffset + row;
            if (index >= entries.size()) {
                break;
            }
            int y = listTop + row * ROW_HEIGHT;
            boolean selected = index == selectedIndex;
            gfx.fill(listLeft, y, listLeft + listWidth, y + ROW_HEIGHT - 2,
                    selected ? 0xFF3E6DB0 : 0xFF2B2B2B);
            ConflictEntry entry = entries.get(index);
            KeyMapping mapping = entry.mapping();
            icons.draw(gfx, entry.modId(), listLeft + 4, y + 3);
            int space = Math.max(1, listWidth - 34);
            String action = mapping == null ? Localization.tr(entry.labelKey())
                    : Component.translatable(mapping.getName()).getString();
            gfx.text(this.font, font.plainSubstrByWidth(action, space), listLeft + 25, y + 3, 0xFFFFFFFF);
            gfx.text(this.font, font.plainSubstrByWidth(metaText(entry), space), listLeft + 25, y + 13, 0xFFB0B0B0);
        }

        drawScrollbar(gfx);
        Component hint = Component.literal(Localization.tr("keybindconflictmenu.hint"));
        gfx.textWithWordWrap(this.font, hint, listLeft, hintY, listWidth, 0xFFA8A8A8);
    }

    private String metaText(ConflictEntry entry) {
        if (entry.mapping() == null) return icons.name(entry.modId());
        String category = entry.mapping().getCategory().label().getString();
        if (entry.isVanilla()) {
            return Localization.tr("keybindconflictmenu.vanillaMod");
        }
        return Localization.tr("keybindconflictmenu.categoryWithMod", category, icons.name(entry.modId()));
    }

    private void drawScrollbar(GuiGraphicsExtractor gfx) {
        if (entries.size() <= visibleRows) {
            return;
        }
        int trackX = listLeft + listWidth - 5;
        int trackTop = listTop;
        int trackHeight = visibleRows * ROW_HEIGHT - 2;
        gfx.fill(trackX, trackTop, trackX + 3, trackTop + trackHeight, 0xFF111111);
        int thumbHeight = Math.max(10, trackHeight * visibleRows / entries.size());
        int movable = Math.max(1, entries.size() - visibleRows);
        int thumbTop = trackTop + (trackHeight - thumbHeight) * scrollOffset / movable;
        gfx.fill(trackX, thumbTop, trackX + 3, thumbTop + thumbHeight, 0xFF7FA8E0);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (finished) {
            return true;
        }
        try {
            if (event.repeat()) return true;
            if (event.isEscape()) {
                closeWith(null);
                return true;
            }
            InputConstants.Key pressed = InputConstants.getKey(event);
            if (event.isConfirmation() || (pressed != null && pressed.equals(triggerKey))) {
                activate(selectedIndex);
                return true;
            }
            if (event.isUp()) {
                moveSelection(-1);
                return true;
            }
            if (event.isDown()) {
                moveSelection(1);
                return true;
            }
            return super.keyPressed(event);
        } catch (Throwable t) {
            KeybindConflictMenu.LOG.warn("[{}] key handling failed: {}",
                    KeybindConflictMenu.MOD_ID, t.toString());
            closeWith(null);
            return true;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (finished) {
            return true;
        }
        try {
            if (event.isLeftMouse()) {
                int index = rowIndexAt(event.x(), event.y());
                if (index >= 0) {
                    selectedIndex = index;
                    activate(index);
                    return true;
                }
            }
            return super.mouseClicked(event, doubleClick);
        } catch (Throwable t) {
            KeybindConflictMenu.LOG.warn("[{}] mouse handling failed: {}",
                    KeybindConflictMenu.MOD_ID, t.toString());
            closeWith(null);
            return true;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (finished) {
            return true;
        }
        if (scrollY == 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        moveSelection(scrollY > 0 ? -1 : 1);
        return true;
    }

    private int rowIndexAt(double x, double y) {
        if (x < listLeft || x > listLeft + listWidth) {
            return -1;
        }
        int rowTop = listTop;
        int rowBottom = listTop + visibleRows * ROW_HEIGHT;
        if (y < rowTop || y >= rowBottom) {
            return -1;
        }
        int row = (int) ((y - rowTop) / ROW_HEIGHT);
        int index = scrollOffset + row;
        return index >= 0 && index < entries.size() ? index : -1;
    }

    private void moveSelection(int delta) {
        if (entries.size() <= 1) {
            return;
        }
        int next = selectedIndex + delta;
        if (next < 0) {
            next = entries.size() - 1;
        } else if (next >= entries.size()) {
            next = 0;
        }
        selectedIndex = next;
        ensureVisible();
    }

    private void ensureVisible() {
        if (selectedIndex < scrollOffset) {
            scrollOffset = selectedIndex;
        } else if (selectedIndex >= scrollOffset + visibleRows) {
            scrollOffset = selectedIndex - visibleRows + 1;
        }
        clampScroll();
    }

    private void clampScroll() {
        int maxOffset = Math.max(0, entries.size() - visibleRows);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));
    }

    private void activate(int index) {
        if (finished || index < 0 || index >= entries.size()) {
            closeWith(null);
            return;
        }
        finished = true;
        KeyConflictController.finish(this, entries.get(index));
    }

    private void closeWith(ConflictEntry chosen) {
        if (finished) {
            return;
        }
        finished = true;
        KeyConflictController.finish(this, chosen);
    }

    @Override
    public void onClose() {
        closeWith(null);
    }
}
