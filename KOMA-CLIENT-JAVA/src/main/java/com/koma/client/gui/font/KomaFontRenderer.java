package com.koma.client.gui.font;

import com.koma.client.util.PersianTextUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * High-DPI supersampled TrueType font renderer for Minecraft 1.8.9.
 * Supports both crisp Latin fonts (Outfit / DM Sans / JetBrains Mono) and full
 * connected Persian/Arabic RTL typography via Vazirmatn Presentation Form atlases.
 */
public class KomaFontRenderer {
    private static final float SUPERSAMPLE = 2.0f;

    private final CharData[] asciiGlyphs = new CharData[256];
    private final Map<Character, CharData> unicodeGlyphs = new HashMap<Character, CharData>();
    private final float logicalSize;
    private final boolean includesPersian;
    private final int atlasWidth;
    private final int atlasHeight;
    private final int[] mcColors = new int[16];

    private int textureId = -1;
    private float fontHeight = 9.0f;
    private boolean ready = false;
    private KomaFontRenderer persianFallback = null;

    private static final class CharData {
        int x, y, w, h;
        int drawW;
        int padLeft;
    }

    public KomaFontRenderer(ResourceLocation ttfLocation, float sizePt) {
        this(ttfLocation, sizePt, false);
    }

    public KomaFontRenderer(ResourceLocation ttfLocation, float sizePt, boolean includesPersian) {
        this.logicalSize = sizePt;
        this.includesPersian = includesPersian;
        this.atlasWidth = includesPersian ? 1024 : 1024;
        this.atlasHeight = includesPersian ? 1024 : 512;
        initMcColorPalette();
        buildAtlas(ttfLocation, sizePt);
    }

    public void setPersianFallback(KomaFontRenderer fallback) {
        this.persianFallback = fallback;
    }

    private void initMcColorPalette() {
        for (int i = 0; i < 16; i++) {
            int j = (i >> 3 & 1) * 85;
            int r = (i >> 2 & 1) * 170 + j;
            int g = (i >> 1 & 1) * 170 + j;
            int b = (i & 1) * 170 + j;
            if (i == 6) r += 85;
            mcColors[i] = ((r & 255) << 16) | ((g & 255) << 8) | (b & 255);
        }
    }

    private Font loadFont(ResourceLocation location, float pixelSize) {
        InputStream stream = null;
        try {
            stream = Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream();
            Font base = Font.createFont(Font.TRUETYPE_FONT, stream);
            return base.deriveFont(Font.PLAIN, pixelSize);
        } catch (Exception ignored) {
            return new Font("SansSerif", Font.PLAIN, Math.round(pixelSize));
        } finally {
            if (stream != null) {
                try { stream.close(); } catch (Exception ignored) {}
            }
        }
    }

    private void buildAtlas(ResourceLocation location, float sizePt) {
        try {
            Font font = loadFont(location, sizePt * SUPERSAMPLE);
            BufferedImage img = new BufferedImage(atlasWidth, atlasHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();

            g.setFont(font);
            g.setColor(new Color(0, 0, 0, 0));
            g.fillRect(0, 0, atlasWidth, atlasHeight);
            g.setColor(Color.WHITE);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            FontMetrics fm = g.getFontMetrics();
            int[] cursor = new int[] { 4, 4, 0 }; // x, y, maxRowH

            // Bake printable ASCII + common symbols
            for (int i = 32; i < 256; i++) {
                packGlyph(g, fm, (char) i, cursor, true);
            }

            // Bake common typographic symbols
            char[] extras = new char[] {
                '\u00b7', '\u2022', '\u2013', '\u2014', '\u00b0', '\u00d7', '\u2026', '\u00ab', '\u00bb',
                '\u2764', '\u2605', '\u2606', '\u25b6', '\u25cf', '\u2713', '\u2715'
            };
            for (char ch : extras) {
                packGlyph(g, fm, ch, cursor, false);
            }

            // Bake all Persian & Arabic contextual forms if enabled
            if (includesPersian) {
                Set<Character> faChars = PersianTextUtil.getAllAtlasChars();
                for (Character ch : faChars) {
                    if (ch >= 32 && ch < 256) continue;
                    packGlyph(g, fm, ch, cursor, false);
                }
            }
            g.dispose();

            this.fontHeight = fm.getHeight() / SUPERSAMPLE;
            DynamicTexture dyn = new DynamicTexture(img);
            this.textureId = dyn.getGlTextureId();

            GlStateManager.bindTexture(this.textureId);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);

            this.ready = true;
        } catch (Throwable t) {
            this.ready = false;
        }
    }

    private void packGlyph(Graphics2D g, FontMetrics fm, char c, int[] cursor, boolean isAsciiSlot) {
        int adv = fm.charWidth(c);
        int ch = fm.getHeight();
        if (adv <= 0) adv = 2;

        // Extra horizontal bleed for cursive Persian connectors so adjacent letters join seamlessly
        int padLeft = includesPersian ? 2 : 1;
        int padRight = includesPersian ? 2 : 1;
        int drawW = adv + padLeft + padRight;
        int cellW = drawW + 2;
        int cellH = ch + 4;

        if (cursor[0] + cellW >= atlasWidth) {
            cursor[0] = 4;
            cursor[1] += cursor[2] + 2;
            cursor[2] = 0;
        }
        if (cursor[1] + cellH >= atlasHeight) return;

        CharData data = new CharData();
        data.x = cursor[0];
        data.y = cursor[1];
        data.w = adv;
        data.drawW = drawW;
        data.padLeft = padLeft;
        data.h = ch;

        if (isAsciiSlot && c < 256) asciiGlyphs[c] = data;
        else unicodeGlyphs.put(c, data);

        g.drawString(String.valueOf(c), cursor[0] + padLeft, cursor[1] + fm.getAscent());

        if (cellH > cursor[2]) cursor[2] = cellH;
        cursor[0] += cellW;
    }

    private CharData lookup(char c) {
        if (c < 256) return asciiGlyphs[c];
        return unicodeGlyphs.get(c);
    }

    public boolean isReady() {
        return ready && textureId != -1;
    }

    public float getHeight() {
        if (!isReady()) return Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT;
        return fontHeight;
    }

    public float getLogicalSize() {
        return logicalSize;
    }

    private String prepareText(String text) {
        if (text == null) return "";
        if (includesPersian && PersianTextUtil.containsRtl(text)) {
            return PersianTextUtil.shapeAndReorder(text);
        }
        return text;
    }

    private KomaFontRenderer routeFor(String text) {
        if (!includesPersian && persianFallback != null && PersianTextUtil.containsRtl(text)) {
            return persianFallback;
        }
        return this;
    }

    public float getStringWidth(String text) {
        if (text == null || text.length() == 0) return 0.0f;
        KomaFontRenderer target = routeFor(text);
        if (target != this) return target.getStringWidth(text);
        if (!isReady()) return Minecraft.getMinecraft().fontRendererObj.getStringWidth(text);

        String s = prepareText(text);
        float width = 0.0f;
        int len = s.length();
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c == '\u00a7' && i + 1 < len) {
                i++;
                continue;
            }
            CharData d = lookup(c);
            if (d != null) {
                width += d.w / SUPERSAMPLE;
            } else {
                width += logicalSize * 0.45f;
            }
        }
        return width;
    }

    public void drawString(String text, float x, float y, int color) {
        KomaFontRenderer target = routeFor(text);
        if (target != this) { target.drawString(text, x, y, color); return; }
        drawStringInternal(prepareText(text), x, y, color, false);
    }

    public void drawStringWithShadow(String text, float x, float y, int color) {
        KomaFontRenderer target = routeFor(text);
        if (target != this) { target.drawStringWithShadow(text, x, y, color); return; }
        String s = prepareText(text);
        int a = (color >>> 24) & 0xFF;
        if (a == 0) a = 255;
        int shadowColor = (Math.round(a * 0.50f) << 24);
        drawStringInternal(s, x + 0.65f, y + 0.65f, shadowColor, true);
        drawStringInternal(s, x, y, color, false);
    }

    public void drawCenteredString(String text, float centerX, float y, int color) {
        drawString(text, centerX - getStringWidth(text) * 0.5f, y, color);
    }

    public void drawCenteredStringWithShadow(String text, float centerX, float y, int color) {
        drawStringWithShadow(text, centerX - getStringWidth(text) * 0.5f, y, color);
    }

    public void drawRightString(String text, float rightX, float y, int color) {
        drawString(text, rightX - getStringWidth(text), y, color);
    }

    public void drawRightStringWithShadow(String text, float rightX, float y, int color) {
        drawStringWithShadow(text, rightX - getStringWidth(text), y, color);
    }

    public List<String> wrapText(String text, float maxWidth) {
        List<String> lines = new ArrayList<String>();
        if (text == null || text.isEmpty()) return lines;
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            String candidate = line.length() == 0 ? word : (line + " " + word);
            if (getStringWidth(candidate) <= maxWidth || line.length() == 0) {
                line.setLength(0);
                line.append(candidate);
            } else {
                lines.add(line.toString());
                line.setLength(0);
                line.append(word);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    public void drawWrappedString(String text, float x, float y, float maxWidth, int color, float lineSpacing) {
        List<String> lines = wrapText(text, maxWidth);
        float curY = y;
        for (String line : lines) {
            drawString(line, x, curY, color);
            curY += getHeight() + lineSpacing;
        }
    }

    private void drawStringInternal(String text, float x, float y, int color, boolean shadowPass) {
        if (text == null || text.length() == 0) return;
        if (!isReady()) {
            Minecraft.getMinecraft().fontRendererObj.drawString(text, (int) x, (int) y, color, false);
            return;
        }

        int a = (color >>> 24) & 0xFF;
        if (a == 0) a = 255;
        float alpha = a / 255.0f;
        float r = ((color >>> 16) & 0xFF) / 255.0f;
        float g = ((color >>> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        GlStateManager.pushMatrix();
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.bindTexture(this.textureId);
        GlStateManager.color(r, g, b, alpha);

        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);

        float drawX = x;
        float invW = 1.0f / atlasWidth;
        float invH = 1.0f / atlasHeight;
        int len = text.length();

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < len) {
                char code = Character.toLowerCase(text.charAt(i + 1));
                int idx = "0123456789abcdef".indexOf(code);
                if (idx >= 0 && !shadowPass) {
                    tess.draw();
                    int mcCol = mcColors[idx];
                    GlStateManager.color(((mcCol >> 16) & 0xFF) / 255.0f,
                            ((mcCol >> 8) & 0xFF) / 255.0f,
                            (mcCol & 0xFF) / 255.0f, alpha);
                    wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                } else if (code == 'r' && !shadowPass) {
                    tess.draw();
                    GlStateManager.color(r, g, b, alpha);
                    wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                }
                i++;
                continue;
            }

            CharData d = lookup(c);
            if (d != null) {
                float adv = d.w / SUPERSAMPLE;
                float qw = d.drawW / SUPERSAMPLE;
                float gh = d.h / SUPERSAMPLE;
                float ox = drawX - (d.padLeft / SUPERSAMPLE);
                float u1 = d.x * invW;
                float v1 = d.y * invH;
                float u2 = (d.x + d.drawW) * invW;
                float v2 = (d.y + d.h) * invH;

                wr.pos(ox, y + gh, 0.0D).tex(u1, v2).endVertex();
                wr.pos(ox + qw, y + gh, 0.0D).tex(u2, v2).endVertex();
                wr.pos(ox + qw, y, 0.0D).tex(u2, v1).endVertex();
                wr.pos(ox, y, 0.0D).tex(u1, v1).endVertex();

                drawX += adv;
            } else {
                drawX += logicalSize * 0.42f;
            }
        }
        tess.draw();

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
