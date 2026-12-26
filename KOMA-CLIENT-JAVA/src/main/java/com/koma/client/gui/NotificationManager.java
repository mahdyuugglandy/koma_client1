package com.koma.client.gui;

import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.gui.ScaledResolution;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Sleek slide-in toast notification manager with RTL Persian support.
 */
public final class NotificationManager {
    private static final class Toast {
        final String title;
        final String body;
        final int accent;
        final long createdMs;
        final long durationMs;

        Toast(String title, String body, int accent, long durationMs) {
            this.title = title;
            this.body = body;
            this.accent = accent;
            this.createdMs = System.currentTimeMillis();
            this.durationMs = durationMs;
        }
    }

    private final List<Toast> queue = new ArrayList<Toast>();

    public synchronized void push(String title, String body, int accent) {
        if (queue.size() >= 4) queue.remove(0);
        queue.add(new Toast(title, body, accent, 2400L));
    }

    public synchronized void render(ScaledResolution sr) {
        if (queue.isEmpty()) return;
        long now = System.currentTimeMillis();
        KomaFontRenderer fBody = KomaFonts.body();
        KomaFontRenderer fSmall = KomaFonts.small();

        int sw = sr.getScaledWidth();
        int sh = sr.getScaledHeight();
        float curY = sh - 46.0f;

        Iterator<Toast> it = queue.iterator();
        while (it.hasNext()) {
            Toast t = it.next();
            long age = now - t.createdMs;
            if (age >= t.durationMs) {
                it.remove();
                continue;
            }
            float in = Math.min(1.0f, age / 180.0f);
            float out = Math.min(1.0f, (t.durationMs - age) / 260.0f);
            float ease = Math.min(in, out);
            ease = 1.0f - (float) Math.pow(1.0f - ease, 2.5);

            float tw = Math.max(128.0f, Math.max(fBody.getStringWidth(t.title), fSmall.getStringWidth(t.body)) + 26.0f);
            float th = 32.0f;
            float slideX = (sw - tw - 10.0f) + (1.0f - ease) * (tw + 16.0f);

            RoundedShader.drawGlow(slideX, curY, tw, th, 7.0f, 8.0f, ColorUtil.withAlpha(0x000000, 0.42f * ease));
            RoundedShader.drawRoundedBorder(slideX, curY, tw, th, 7.0f,
                    ColorUtil.withAlpha(0x0E131D, 0.94f * ease),
                    1.0f, ColorUtil.withAlpha(t.accent, 0.65f * ease));
            RoundedShader.drawRounded(slideX + 4.0f, curY + 7.0f, 2.2f, th - 14.0f, 1.1f,
                    ColorUtil.withAlpha(t.accent, ease));

            fBody.drawString(t.title, slideX + 12.0f, curY + 5.5f, ColorUtil.withAlpha(ColorUtil.TEXT_PRIMARY, ease));
            fSmall.drawString(t.body, slideX + 12.0f, curY + 18.0f, ColorUtil.withAlpha(ColorUtil.TEXT_MUTED, ease));

            // Life progress hairline
            float rem = 1.0f - (age / (float) t.durationMs);
            RoundedShader.drawRounded(slideX + 6.0f, curY + th - 2.2f, (tw - 12.0f) * rem, 1.4f, 0.7f,
                    ColorUtil.withAlpha(t.accent, 0.78f * ease));

            curY -= th + 6.0f;
        }
    }
}
