package com.koma.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/**
 * Premium OpenGL rendering utilities for Minecraft 1.8.9 (OptiFine FastRender safe).
 * Provides smooth anti-aliased rounded panels, soft glow drop shadows, gradient fills,
 * animated toggle switches, sliders, and scissor clipping.
 */
public final class RenderUtil {
    private static final int ARC_SEGMENTS = 10;

    private RenderUtil() {}

    public static void drawRoundedPanel(int left, int top, int right, int bottom, int fillColor, int borderColor) {
        drawRoundedRect(left, top, right, bottom, 5.0f, fillColor);
        drawRoundedOutline(left, top, right, bottom, 5.0f, 1.0f, borderColor);
    }

    public static void drawBorderedRect(int left, int top, int right, int bottom, int fillColor, int borderColor) {
        Gui.drawRect(left, top, right, bottom, fillColor);
        Gui.drawRect(left, top, right, top + 1, borderColor);
        Gui.drawRect(left, bottom - 1, right, bottom, borderColor);
        Gui.drawRect(left, top + 1, left + 1, bottom - 1, borderColor);
        Gui.drawRect(right - 1, top + 1, right, bottom - 1, borderColor);
    }

    /**
     * Draws a true smooth rounded rectangle using GL_POLYGON corner arcs.
     */
    public static void drawRoundedRect(float x1, float y1, float x2, float y2, float radius, int color) {
        float w = x2 - x1;
        float h = y2 - y1;
        if (w <= 0 || h <= 0) return;
        float r = Math.min(radius, Math.min(w, h) * 0.5f);

        float a = ((color >> 24) & 0xFF) / 255.0F;
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(red, green, blue, a);
        GL11.glDisable(GL11.GL_CULL_FACE);

        GL11.glBegin(GL11.GL_POLYGON);
        emitCornerArc(x2 - r, y1 + r, r, -90.0, 0.0);
        emitCornerArc(x2 - r, y2 - r, r, 0.0, 90.0);
        emitCornerArc(x1 + r, y2 - r, r, 90.0, 180.0);
        emitCornerArc(x1 + r, y1 + r, r, 180.0, 270.0);
        GL11.glEnd();

        GL11.glEnable(GL11.GL_CULL_FACE);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    /**
     * Draws a crisp rounded outline border using GL_LINE_LOOP.
     */
    public static void drawRoundedOutline(float x1, float y1, float x2, float y2, float radius, float lineWidth, int color) {
        float w = x2 - x1;
        float h = y2 - y1;
        if (w <= 0 || h <= 0) return;
        float r = Math.min(radius, Math.min(w, h) * 0.5f);

        float a = ((color >> 24) & 0xFF) / 255.0F;
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(red, green, blue, a);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        GL11.glLineWidth(lineWidth);

        GL11.glBegin(GL11.GL_LINE_LOOP);
        emitCornerArc(x2 - r, y1 + r, r, -90.0, 0.0);
        emitCornerArc(x2 - r, y2 - r, r, 0.0, 90.0);
        emitCornerArc(x1 + r, y2 - r, r, 90.0, 180.0);
        emitCornerArc(x1 + r, y1 + r, r, 180.0, 270.0);
        GL11.glEnd();

        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    /**
     * Multi-pass soft drop shadow / ambient violet glow behind elevated 3D panels.
     */
    public static void drawSoftGlow(float x1, float y1, float x2, float y2, float radius, int spread, int baseColor, float maxAlpha) {
        int steps = Math.max(2, Math.min(8, spread));
        for (int i = steps; i >= 1; i--) {
            float t = (float) i / (float) steps;
            float expand = i * 2.2f;
            float alpha = maxAlpha * (1.0f - t * 0.78f) * 0.24f;
            drawRoundedRect(x1 - expand, y1 - expand, x2 + expand, y2 + expand,
                    radius + expand * 0.7f, ColorUtil.withAlpha(baseColor, alpha));
        }
    }

    /**
     * Draws a vertical gradient rectangle (useful for glass sheen & specular highlights).
     */
    public static void drawVerticalGradient(float x1, float y1, float x2, float y2, int topColor, int bottomColor) {
        float ta = ((topColor >> 24) & 0xFF) / 255.0F;
        float tr = ((topColor >> 16) & 0xFF) / 255.0F;
        float tg = ((topColor >> 8) & 0xFF) / 255.0F;
        float tb = (topColor & 0xFF) / 255.0F;
        float ba = ((bottomColor >> 24) & 0xFF) / 255.0F;
        float br = ((bottomColor >> 16) & 0xFF) / 255.0F;
        float bg = ((bottomColor >> 8) & 0xFF) / 255.0F;
        float bb = (bottomColor & 0xFF) / 255.0F;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        wr.pos(x2, y1, 0.0D).color(tr, tg, tb, ta).endVertex();
        wr.pos(x1, y1, 0.0D).color(tr, tg, tb, ta).endVertex();
        wr.pos(x1, y2, 0.0D).color(br, bg, bb, ba).endVertex();
        wr.pos(x2, y2, 0.0D).color(br, bg, bb, ba).endVertex();
        tess.draw();

        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * Smooth sliding pill switch used inside KomaClickGui.
     */
    public static void drawToggleSwitch(float x, float y, float w, float h, float progress, int activeColor) {
        float t = Math.max(0.0f, Math.min(1.0f, progress));
        int trackColor = ColorUtil.lerpColor(0xFF262638, activeColor, t);
        float r = h * 0.5f;
        drawRoundedRect(x, y, x + w, y + h, r, trackColor);
        drawRoundedOutline(x, y, x + w, y + h, r, 0.8f, ColorUtil.lerpColor(0xFF3A3852, ColorUtil.ACCENT_SOFT, t));

        float knobPad = 2.0f;
        float knobSize = h - knobPad * 2.0f;
        float knobX = x + knobPad + (w - knobSize - knobPad * 2.0f) * t;
        drawRoundedRect(knobX, y + knobPad, knobX + knobSize, y + knobPad + knobSize, knobSize * 0.5f, 0xFFFFFFFF);
    }

    /**
     * Smooth draggable slider track with accent fill and circular thumb.
     */
    public static void drawSlider(float x, float y, float w, float h, float progress, int accentColor) {
        float t = Math.max(0.0f, Math.min(1.0f, progress));
        drawRoundedRect(x, y, x + w, y + h, h * 0.5f, 0xFF262638);
        float fillW = Math.max(h, w * t);
        drawRoundedRect(x, y, x + fillW, y + h, h * 0.5f, accentColor);

        float thumbR = h * 0.85f;
        float tx = x + w * t;
        float ty = y + h * 0.5f;
        drawRoundedRect(tx - thumbR, ty - thumbR, tx + thumbR, ty + thumbR, thumbR, 0xFFFFFFFF);
        drawRoundedOutline(tx - thumbR, ty - thumbR, tx + thumbR, ty + thumbR, thumbR, 1.0f, accentColor);
    }

    public static void drawFloatRect(float left, float top, float right, float bottom, int color) {
        float a = ((color >> 24) & 0xFF) / 255.0F;
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(r, g, b, a);
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        wr.pos(left, bottom, 0.0D).endVertex();
        wr.pos(right, bottom, 0.0D).endVertex();
        wr.pos(right, top, 0.0D).endVertex();
        wr.pos(left, top, 0.0D).endVertex();
        tess.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void drawCircleOutline(float cx, float cy, float radius, float lineWidth, int color) {
        float a = ((color >> 24) & 0xFF) / 255.0F;
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(r, g, b, a);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(lineWidth);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        int segments = 28;
        for (int i = 0; i < segments; i++) {
            double angle = (Math.PI * 2.0D * i) / segments;
            GL11.glVertex2d(cx + Math.cos(angle) * radius, cy + Math.sin(angle) * radius);
        }
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void enableScissor(int x, int y, int width, int height) {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc);
        int scale = sr.getScaleFactor();
        int sx = x * scale;
        int sy = mc.displayHeight - (y + height) * scale;
        int sw = Math.max(0, width * scale);
        int sh = Math.max(0, height * scale);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(sx, sy, sw, sh);
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private static void emitCornerArc(double cx, double cy, double r, double startDeg, double endDeg) {
        for (int i = 0; i <= ARC_SEGMENTS; i++) {
            double rad = Math.toRadians(startDeg + ((endDeg - startDeg) * i) / ARC_SEGMENTS);
            GL11.glVertex2d(cx + Math.cos(rad) * r, cy + Math.sin(rad) * r);
        }
    }
}
