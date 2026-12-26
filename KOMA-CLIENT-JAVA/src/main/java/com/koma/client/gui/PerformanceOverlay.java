package com.koma.client.gui;

import com.koma.client.KomaClient;
import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.perf.PerformanceManager;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;

/**
 * Compact SDF glass performance dashboard displaying real FPS, frame time, heap RAM,
 * Java version, CPU core count, and OpenGL GPU renderer.
 */
public final class PerformanceOverlay {
    private PerformanceOverlay() {}

    public static void render(int x, int y, float alpha) {
        PerformanceManager pm = KomaClient.INSTANCE.performanceManager;
        KomaFontRenderer fSmall = KomaFonts.small();
        KomaFontRenderer fMono = KomaFonts.mono();

        String title = "PERFORMANCE  ·  " + pm.preset.name();
        String[] lines = new String[] {
            "FPS    " + Minecraft.getDebugFPS(),
            String.format("FRAME  %.2f ms avg  /  %.1f ms max", pm.getAverageFrameTimeMs(), pm.getWorstFrameTimeMs()),
            "RAM    " + pm.getUsedMemoryMb() + " / " + pm.getMaxMemoryMb() + " MB",
            "JAVA   " + System.getProperty("java.version") + " (" + Runtime.getRuntime().availableProcessors() + " cores)",
            "GPU    " + trimGpu(pm.getGpuRenderer())
        };

        float maxW = fSmall.getStringWidth(title);
        for (String line : lines) {
            float lw = fMono.getStringWidth(line);
            if (lw > maxW) maxW = lw;
        }
        float w = maxW + 18.0f;
        float h = lines.length * 11.0f + 22.0f;

        RoundedShader.drawGlow(x, y, w, h, 8.0f, 8.0f, ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, 0.20f * alpha));
        RoundedShader.drawRoundedGradientBorder(x, y, w, h, 8.0f,
                ColorUtil.withAlpha(0x131320, alpha * 0.90f),
                ColorUtil.withAlpha(0x0B0B13, alpha * 0.92f),
                1.0f, ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, alpha * 0.55f));

        fSmall.drawString(title, x + 9.0f, y + 6.0f, ColorUtil.withAlpha(ColorUtil.ACCENT_SOFT, Math.max(0.5f, alpha)));

        for (int i = 0; i < lines.length; i++) {
            int col = i == 0 ? ColorUtil.TEXT_PRIMARY : ColorUtil.TEXT_MUTED;
            fMono.drawString(lines[i], x + 9.0f, y + 18.5f + i * 11.0f,
                    ColorUtil.withAlpha(col, Math.max(0.5f, alpha)));
        }
    }

    private static String trimGpu(String gpu) {
        if (gpu == null) return "Unknown";
        return gpu.length() > 28 ? (gpu.substring(0, 27) + "...") : gpu;
    }
}
