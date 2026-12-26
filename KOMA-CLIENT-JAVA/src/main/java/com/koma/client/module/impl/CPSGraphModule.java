package com.koma.client.module.impl;

import com.koma.client.KomaClient;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

/**
 * Real-time OpenGL sparkline chart plotting recent CPS history with SDF glass card chrome.
 */
public class CPSGraphModule extends Module {
    private static final int SAMPLES = 48;
    private final int[] history = new int[SAMPLES];
    private int head = 0;
    private long lastSampleMs = 0L;

    public final ModuleSetting showBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public CPSGraphModule() {
        super("cps_graph", "CPS Graph", ModuleCategory.COMBAT, "Live sparkline graph of click rate.", false, 0);
    }

    public void render(int x, int y, float alpha) {
        CPSCounterModule cpsMod = KomaClient.INSTANCE.moduleManager.getModule(CPSCounterModule.class);
        int current = cpsMod != null ? cpsMod.getLeftCps() : 0;
        long now = System.currentTimeMillis();
        if (now - lastSampleMs >= 120L) {
            history[head] = current;
            head = (head + 1) % SAMPLES;
            lastSampleMs = now;
        }

        int w = 88;
        int h = 28;
        if (showBg.getBoolean()) {
            RoundedShader.drawRoundedGradientBorder(x, y, w, h, 5.5f,
                    ColorUtil.withAlpha(0x131320, alpha * 0.84f),
                    ColorUtil.withAlpha(0x0B0B14, alpha * 0.88f),
                    0.9f, ColorUtil.withAlpha(0xFFFFFF, alpha * 0.11f));
        }

        int maxCps = 12;
        for (int i = 0; i < SAMPLES; i++) {
            if (history[i] > maxCps) maxCps = history[i];
        }

        int col = ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, alpha);
        float a = ((col >> 24) & 0xFF) / 255.0F;
        float r = ((col >> 16) & 0xFF) / 255.0F;
        float g = ((col >> 8) & 0xFF) / 255.0F;
        float b = (col & 0xFF) / 255.0F;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.color(r, g, b, a);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(1.5F);
        GL11.glBegin(GL11.GL_LINE_STRIP);
        for (int i = 0; i < SAMPLES; i++) {
            int val = history[(head + i) % SAMPLES];
            float px = x + 4.0f + ((w - 8.0f) * i) / (SAMPLES - 1);
            float py = y + h - 4.0f - ((h - 8.0f) * val) / (float) maxCps;
            GL11.glVertex2f(px, py);
        }
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
