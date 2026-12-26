package com.koma.client.hud;

import com.koma.client.KomaClient;
import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.util.ColorUtil;
import com.koma.client.util.I18nKoma;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;

/**
 * KOMA CLIENT 3.0 HUD Editor with SDF glass frames, center snap guides,
 * custom glass buttons, scroll-to-scale, Shift+scroll opacity, and right-click hide.
 */
public class HudEditorScreen extends GuiScreen {
    private HudElement dragging = null;
    private HudElement hovered = null;
    private float dragOffsetX = 0.0f;
    private float dragOffsetY = 0.0f;
    private boolean snapToGrid = true;

    @Override
    public void initGui() {
        buttonList.clear();
        buttonList.add(new EditorGlassButton(1, width / 2 - 110, height - 30, 106, 22, snapLabel(), true));
        buttonList.add(new EditorGlassButton(2, width / 2 + 4, height - 30, 106, 22, I18nKoma.tr("RESET_LAYOUT", "Reset Layout"), false));
    }

    private String snapLabel() {
        return snapToGrid ? I18nKoma.tr("SNAP_ON", "Snap Grid: ON") : I18nKoma.tr("SNAP_OFF", "Snap Grid: OFF");
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) {
            snapToGrid = !snapToGrid;
            button.displayString = snapLabel();
        } else if (button.id == 2) {
            KomaClient.INSTANCE.hudManager.resetAll();
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && hovered != null) {
            int dir = wheel > 0 ? 1 : -1;
            if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) {
                hovered.opacity = Math.max(0.2f, Math.min(1.0f, hovered.opacity + dir * 0.05f));
            } else {
                hovered.scale = Math.max(0.5f, Math.min(2.0f, hovered.scale + dir * 0.05f));
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        RenderUtil.drawVerticalGradient(0, 0, width, height, 0x7A06060B, 0x8E120C22);

        if (snapToGrid) {
            for (int gx = 0; gx < width; gx += Math.max(1, width / 10)) {
                Gui.drawRect(gx, 0, gx + 1, height, 0x12FFFFFF);
            }
            for (int gy = 0; gy < height; gy += Math.max(1, height / 10)) {
                Gui.drawRect(0, gy, width, gy + 1, 0x12FFFFFF);
            }
            Gui.drawRect(width / 2, 0, width / 2 + 1, height, ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.36f));
            Gui.drawRect(0, height / 2, width, height / 2 + 1, ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.36f));
        }

        KomaClient.INSTANCE.hudManager.renderAll(new ScaledResolution(mc), true);

        KomaFontRenderer fSmall = KomaFonts.small();
        KomaFontRenderer fMono = KomaFonts.mono();

        hovered = null;
        for (HudElement el : KomaClient.INSTANCE.hudManager.getElements()) {
            int x = Math.round((el.xPercent / 100.0f) * width);
            int y = Math.round((el.yPercent / 100.0f) * height);
            int bw = Math.round(el.baseWidth * el.scale);
            int bh = Math.round(el.baseHeight * el.scale);
            boolean inside = mouseX >= x && mouseX <= x + bw && mouseY >= y && mouseY <= y + bh;
            if (inside) hovered = el;

            boolean active = inside || dragging == el;
            int fill = el.visible
                    ? (active ? ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, 0.22f) : 0x1812121D)
                    : 0x442A141E;
            int border = el.visible
                    ? (active ? ColorUtil.ACCENT_SOFT : ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, 0.55f))
                    : 0xCCEF4444;

            RoundedShader.drawRoundedBorder(x, y, bw, bh, 5.5f, fill, active ? 1.3f : 0.9f, border);

            if (active && el.visible) {
                RoundedShader.drawRounded(x + bw - 5, y + bh - 5, 4, 4, 2.0f, ColorUtil.ACCENT_SOFT);
            }

            if (active || !el.visible) {
                String tag = el.visible
                        ? String.format("%s  (%.0f%%, %.0f%% · %.2fx)", el.label, el.xPercent, el.yPercent, el.scale)
                        : (el.label + " (Hidden)");
                float tw = fMono.getStringWidth(tag) + 10.0f;
                float tagY = Math.max(22.0f, y - 14.0f);
                RoundedShader.drawRoundedBorder(x, tagY, tw, 12.0f, 4.0f, 0xE60D0D17, 0.8f,
                        el.visible ? ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.65f) : ColorUtil.STATUS_ERROR);
                fMono.drawString(tag, x + 5.0f, tagY + 2.5f,
                        el.visible ? ColorUtil.ACCENT_SOFT : ColorUtil.STATUS_ERROR);
            }
        }

        // Top floating frosted hint bar
        float barW = Math.min(width - 24, 456.0f);
        float barX = (width - barW) * 0.5f;
        RoundedShader.drawGlow(barX, 6, barW, 19, 9.5f, 8.0f, ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, 0.25f));
        RoundedShader.drawRoundedBorder(barX, 6, barW, 19, 9.5f, 0xD80D0D17, 1.0f,
                ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.52f));
        fSmall.drawCenteredString(
                I18nKoma.tr("HUD_HELP", "KOMA HUD Editor   ·   Drag: Move   ·   Scroll: Scale   ·   Shift+Scroll: Opacity   ·   R-Click: Hide"),
                width * 0.5f, 11.2f, ColorUtil.TEXT_PRIMARY);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        for (HudElement el : KomaClient.INSTANCE.hudManager.getElements()) {
            int x = Math.round((el.xPercent / 100.0f) * width);
            int y = Math.round((el.yPercent / 100.0f) * height);
            int bw = Math.round(el.baseWidth * el.scale);
            int bh = Math.round(el.baseHeight * el.scale);
            if (mouseX >= x && mouseX <= x + bw && mouseY >= y && mouseY <= y + bh) {
                if (mouseButton == 0) {
                    dragging = el;
                    dragOffsetX = mouseX - x;
                    dragOffsetY = mouseY - y;
                    return;
                } else if (mouseButton == 1) {
                    el.visible = !el.visible;
                    return;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (dragging != null && width > 0 && height > 0) {
            float xp = ((mouseX - dragOffsetX) / (float) width) * 100.0f;
            float yp = ((mouseY - dragOffsetY) / (float) height) * 100.0f;
            if (snapToGrid) {
                xp = Math.round(xp * 2.0f) / 2.0f;
                yp = Math.round(yp * 2.0f) / 2.0f;
            }
            dragging.xPercent = Math.max(0.0f, Math.min(95.0f, xp));
            dragging.yPercent = Math.max(0.0f, Math.min(95.0f, yp));
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = null;
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void onGuiClosed() {
        KomaClient.INSTANCE.configManager.save(
                KomaClient.INSTANCE.moduleManager,
                KomaClient.INSTANCE.hudManager,
                KomaClient.INSTANCE.performanceManager
        );
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static class EditorGlassButton extends GuiButton {
        private final boolean accent;

        EditorGlassButton(int id, int x, int y, int w, int h, String text, boolean accent) {
            super(id, x, y, w, h, text);
            this.accent = accent;
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!visible) return;
            hovered = mouseX >= xPosition && mouseY >= yPosition
                    && mouseX < xPosition + width && mouseY < yPosition + height;
            int top = accent
                    ? (hovered ? ColorUtil.ACCENT_VIOLET : ColorUtil.ACCENT_PURPLE)
                    : (hovered ? 0xE6221C3A : 0xD8141422);
            int bot = accent ? ColorUtil.ACCENT_PURPLE : 0xD80D0D16;
            int border = accent ? ColorUtil.ACCENT_SOFT : (hovered ? ColorUtil.ACCENT_VIOLET : ColorUtil.withAlpha(0xFFFFFF, 0.14f));
            RoundedShader.drawRoundedGradientBorder(xPosition, yPosition, width, height, 7.0f, top, bot, 1.0f, border);
            KomaFontRenderer f = KomaFonts.body();
            f.drawCenteredString(displayString, xPosition + width * 0.5f,
                    yPosition + (height - f.getHeight()) * 0.5f + 0.5f, 0xFFFFFFFF);
        }
    }
}
