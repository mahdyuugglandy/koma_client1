package com.koma.client.gui;

import com.koma.client.KomaClient;
import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.BlurUtil;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.hud.HudEditorScreen;
import com.koma.client.util.ColorUtil;
import com.koma.client.util.I18nKoma;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

/**
 * KOMA CLIENT 4.0 Main Menu — crisp flat 2D frosted glass over high-res backdrop,
 * instant EN / FA Persian RTL toggle, zero 3D skew.
 */
public class KomaMainMenu extends GuiScreen {
    private static final ResourceLocation KOMA_LOGO = new ResourceLocation("komaclient", "textures/gui/koma_logo.png");
    private static final ResourceLocation MENU_BG = new ResourceLocation("komaclient", "textures/gui/menu_bg.png");
    private static final float BG_ASPECT = 1280.0f / 720.0f;

    private float openProgress = 0.0f;
    private long lastNanos = 0L;

    @Override
    public void initGui() {
        rebuildButtons();
        openProgress = 0.0f;
        lastNanos = System.nanoTime();
    }

    private void rebuildButtons() {
        buttonList.clear();
        int bw = 212;
        int bx = width / 2 - bw / 2;
        int by = height / 2 - 18;

        buttonList.add(new KomaGlassButton(1, bx, by, bw, 26, I18nKoma.tr("SINGLEPLAYER", "Singleplayer"), true));
        buttonList.add(new KomaGlassButton(2, bx, by + 32, bw, 26, I18nKoma.tr("MULTIPLAYER", "Multiplayer"), false));
        buttonList.add(new KomaGlassButton(3, bx, by + 64, 103, 24, I18nKoma.tr("CLICK_GUI", "Click GUI"), false));
        buttonList.add(new KomaGlassButton(4, bx + 109, by + 64, 103, 24, I18nKoma.tr("HUD_EDITOR", "HUD Editor"), false));
        buttonList.add(new KomaGlassButton(5, bx, by + 94, 103, 24, I18nKoma.tr("SETTINGS", "Settings"), false));
        buttonList.add(new KomaGlassButton(6, bx + 109, by + 94, 103, 24, I18nKoma.tr("PACKS", "Packs"), false));
        buttonList.add(new KomaGlassButton(0, bx, by + 124, bw, 22, I18nKoma.tr("EXIT", "Exit Game"), false));
        buttonList.add(new KomaGlassButton(7, width - 66, 12, 54, 20, I18nKoma.isRtl() ? "FA | EN" : "EN | \u0641\u0627", false));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 1: mc.displayGuiScreen(new GuiSelectWorld(this)); break;
            case 2: mc.displayGuiScreen(new GuiMultiplayer(this)); break;
            case 3: mc.displayGuiScreen(new KomaClickGui()); break;
            case 4: mc.displayGuiScreen(new HudEditorScreen()); break;
            case 5: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case 6: mc.displayGuiScreen(new GuiScreenResourcePacks(this)); break;
            case 7:
                I18nKoma.toggleLanguage();
                rebuildButtons();
                break;
            case 0: mc.shutdown(); break;
            default: break;
        }
    }

    private void drawBackdrop() {
        try {
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            mc.getTextureManager().bindTexture(MENU_BG);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);

            float screenAspect = width / (float) Math.max(1, height);
            float u1 = 0.0f, u2 = 1.0f, v1 = 0.0f, v2 = 1.0f;
            if (screenAspect > BG_ASPECT) {
                float vis = BG_ASPECT / screenAspect;
                v1 = (1.0f - vis) * 0.5f;
                v2 = 1.0f - v1;
            } else {
                float vis = screenAspect / BG_ASPECT;
                u1 = (1.0f - vis) * 0.5f;
                u2 = 1.0f - u1;
            }

            Tessellator tess = Tessellator.getInstance();
            WorldRenderer wr = tess.getWorldRenderer();
            wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
            wr.pos(0, height, 0).tex(u1, v2).endVertex();
            wr.pos(width, height, 0).tex(u2, v2).endVertex();
            wr.pos(width, 0, 0).tex(u2, v1).endVertex();
            wr.pos(0, 0, 0).tex(u1, v1).endVertex();
            tess.draw();
        } catch (Throwable ignored) {
            RenderUtil.drawVerticalGradient(0, 0, width, height, 0xFF070A10, 0xFF0F172A);
        }

        // Clean neutral slate scrim (no heavy purple tint)
        RenderUtil.drawVerticalGradient(0, 0, width, height,
                ColorUtil.withAlpha(0x060A10, 0.36f),
                ColorUtil.withAlpha(0x080D16, 0.62f));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = System.nanoTime();
        float dt = lastNanos == 0L ? 0.016f : Math.min(0.06f, (now - lastNanos) / 1000000000.0f);
        lastNanos = now;

        openProgress = Math.min(1.0f, openProgress + dt * 5.0f);
        float ease = 1.0f - (float) Math.pow(1.0f - openProgress, 3.0);

        drawBackdrop();

        int cardW = 262;
        int cardH = 282;
        int cardX = width / 2 - cardW / 2;
        int cardY = height / 2 - 118;

        GlStateManager.pushMatrix();
        GlStateManager.translate(width * 0.5f, height * 0.5f, 0.0f);
        float s = 0.96f + 0.04f * ease;
        GlStateManager.scale(s, s, 1.0f);
        GlStateManager.translate(-width * 0.5f, -height * 0.5f, 0.0f);

        RoundedShader.drawGlow(cardX, cardY + 4, cardW, cardH, 16.0f, 22.0f, ColorUtil.withAlpha(0x000000, 0.55f * ease));
        BlurUtil.drawFrostedRoundedRect(cardX, cardY, cardW, cardH, 15.0f, 12.0f,
                ColorUtil.withAlpha(0x0A0E16, 0.68f), ease);
        RoundedShader.drawRoundedGradientBorder(cardX, cardY, cardW, cardH, 15.0f,
                ColorUtil.withAlpha(0x131B29, 0.44f * ease),
                ColorUtil.withAlpha(0x090D15, 0.68f * ease),
                1.0f, ColorUtil.withAlpha(0xFFFFFF, 0.14f * ease));

        // Logo emblem
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(1.0F, 1.0F, 1.0F, ease);
        mc.getTextureManager().bindTexture(KOMA_LOGO);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        Gui.drawModalRectWithCustomSizedTexture(width / 2 - 22, cardY + 18, 0, 0, 44, 44, 44, 44);
        GlStateManager.disableBlend();

        KomaFontRenderer fTitle = KomaFonts.title();
        KomaFontRenderer fSmall = KomaFonts.small();
        KomaFontRenderer fMono = KomaFonts.mono();

        fTitle.drawCenteredString("KOMA CLIENT", width / 2.0f, cardY + 65, ColorUtil.TEXT_PRIMARY);
        fSmall.drawCenteredString(I18nKoma.tr("MAIN_SUBTITLE", "4.0  ·  Universal Minecraft 1.8.9"),
                width / 2.0f, cardY + 84, ColorUtil.ACCENT_SOFT);

        super.drawScreen(mouseX, mouseY, partialTicks);
        GlStateManager.popMatrix();

        // Bottom crisp info bar
        fSmall.drawString("Minecraft 1.8.9  ·  All Forge Builds  ·  42 Modules", 14, height - 16,
                ColorUtil.withAlpha(ColorUtil.TEXT_MUTED, 0.9f));
        String user = mc.getSession() != null ? mc.getSession().getUsername() : "Player";
        String right = user + "  ·  " + ColorUtil.getThemeName();
        fMono.drawString(right, width - fMono.getStringWidth(right) - 14, height - 16,
                ColorUtil.withAlpha(ColorUtil.TEXT_MUTED, 0.9f));
    }

    private static class KomaGlassButton extends GuiButton {
        private final boolean primary;

        KomaGlassButton(int id, int x, int y, int width, int height, String text, boolean primary) {
            super(id, x, y, width, height, text);
            this.primary = primary;
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!this.visible) return;
            this.hovered = mouseX >= xPosition && mouseY >= yPosition
                    && mouseX < xPosition + width && mouseY < yPosition + height;

            int topFill = primary
                    ? (hovered ? ColorUtil.ACCENT_VIOLET : ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.92f))
                    : (hovered ? 0xE21B2436 : 0xB80E1420);
            int botFill = primary
                    ? ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, 0.95f)
                    : (hovered ? 0xE2131A29 : 0xB80A0F18);
            int border = primary
                    ? ColorUtil.withAlpha(ColorUtil.ACCENT_SOFT, hovered ? 0.95f : 0.72f)
                    : (hovered ? ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.85f) : ColorUtil.withAlpha(0xFFFFFF, 0.12f));

            if (hovered && primary) {
                RoundedShader.drawGlow(xPosition, yPosition, width, height, 8.0f, 6.0f,
                        ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.45f));
            }
            RoundedShader.drawRoundedGradientBorder(xPosition, yPosition, width, height, 8.0f,
                    topFill, botFill, 1.0f, border);

            KomaFontRenderer font = KomaFonts.body();
            font.drawCenteredString(displayString, xPosition + width * 0.5f,
                    yPosition + (height - font.getHeight()) * 0.5f + 0.5f,
                    hovered || primary ? 0xFFFFFFFF : ColorUtil.TEXT_PRIMARY);
        }
    }
}
