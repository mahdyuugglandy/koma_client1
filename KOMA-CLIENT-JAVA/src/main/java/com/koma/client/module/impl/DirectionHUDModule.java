package com.koma.client.module.impl;

import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

/**
 * Displays facing cardinal direction and yaw angle with SDF glass pill and JetBrains Mono readout.
 */
public class DirectionHUDModule extends Module {
    private static final String[] CARDINALS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    public final ModuleSetting showDegrees = addSetting(ModuleSetting.bool("deg", "Show Yaw", true));
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public DirectionHUDModule() {
        super("direction_hud", "Direction HUD", ModuleCategory.HUD, "Displays compass direction and yaw angle.", true, 0);
    }

    public void render(int x, int y, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        float yaw = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw);
        float norm = (yaw + 360.0f) % 360.0f;
        int idx = Math.round(norm / 45.0f) & 7;
        String prev = CARDINALS[(idx + 7) & 7];
        String curr = CARDINALS[idx];
        String next = CARDINALS[(idx + 1) & 7];

        String center = showDegrees.getBoolean() ? (curr + "  " + Math.round(yaw) + "\u00b0") : curr;
        KomaFontRenderer mono = KomaFonts.mono();
        float w = 116.0f;
        float h = 16.0f;
        if (drawBg.getBoolean()) {
            RoundedShader.drawRoundedGradientBorder(x, y, w, h, 5.5f,
                    ColorUtil.withAlpha(0x131320, alpha * 0.84f),
                    ColorUtil.withAlpha(0x0B0B14, alpha * 0.88f),
                    0.9f, ColorUtil.withAlpha(0xFFFFFF, alpha * 0.11f));
        }
        int muted = ColorUtil.withAlpha(ColorUtil.TEXT_MUTED, Math.max(0.5f, alpha));
        int accent = ColorUtil.withAlpha(ColorUtil.ACCENT_SOFT, Math.max(0.5f, alpha));
        float ty = y + (h - mono.getHeight()) * 0.5f + 0.5f;
        mono.drawStringWithShadow(prev, x + 8.0f, ty, muted);
        mono.drawCenteredStringWithShadow(center, x + w * 0.5f, ty, accent);
        mono.drawStringWithShadow(next, x + w - mono.getStringWidth(next) - 8.0f, ty, muted);
    }
}
