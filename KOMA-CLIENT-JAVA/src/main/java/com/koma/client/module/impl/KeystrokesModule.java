package com.koma.client.module.impl;

import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import com.koma.client.util.KeybindUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import org.lwjgl.input.Mouse;

/**
 * Renders live WASD, Space, LMB, and RMB key states with SDF glass chrome and Outfit/Mono typography.
 */
public class KeystrokesModule extends Module {
    public final ModuleSetting showMouse = addSetting(ModuleSetting.bool("mouse", "Show LMB / RMB", true));
    public final ModuleSetting showSpace = addSetting(ModuleSetting.bool("space", "Show Space Bar", true));
    public final ModuleSetting showCps = addSetting(ModuleSetting.bool("cps", "CPS Inside Keys", true));
    public final ModuleSetting activeColor = addSetting(ModuleSetting.color("color", "Pressed Color", 0,
            ColorUtil.ACCENT_PURPLE, ColorUtil.ACCENT_VIOLET, 0xFF38BDF8, 0xFFFFFFFF));

    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", ModuleCategory.HUD, "Displays live movement and mouse clicks.", true, 0);
    }

    public int getRenderedWidth() {
        return 76;
    }

    public int getRenderedHeight() {
        int h = 50;
        if (showMouse.getBoolean()) h += 22;
        if (showSpace.getBoolean()) h += 14;
        return h;
    }

    public void render(int x, int y, float alpha, int leftCps, int rightCps) {
        Minecraft mc = Minecraft.getMinecraft();
        GameSettings gs = mc.gameSettings;
        KomaFontRenderer fBody = KomaFonts.body();
        KomaFontRenderer fMono = KomaFonts.mono();

        int keySize = 24;
        int gap = 2;
        int pressedBg = activeColor.getColor();

        drawKey(fBody, "W", x + keySize + gap, y, keySize, keySize, KeybindUtil.isKeyBindDown(gs.keyBindForward), alpha, pressedBg);
        drawKey(fBody, "A", x, y + keySize + gap, keySize, keySize, KeybindUtil.isKeyBindDown(gs.keyBindLeft), alpha, pressedBg);
        drawKey(fBody, "S", x + keySize + gap, y + keySize + gap, keySize, keySize, KeybindUtil.isKeyBindDown(gs.keyBindBack), alpha, pressedBg);
        drawKey(fBody, "D", x + (keySize + gap) * 2, y + keySize + gap, keySize, keySize, KeybindUtil.isKeyBindDown(gs.keyBindRight), alpha, pressedBg);

        int nextY = y + (keySize + gap) * 2;
        int fullW = keySize * 3 + gap * 2;

        if (showMouse.getBoolean()) {
            int halfW = (fullW - gap) / 2;
            String lLabel = showCps.getBoolean() ? ("L " + leftCps) : "LMB";
            String rLabel = showCps.getBoolean() ? ("R " + rightCps) : "RMB";
            drawKey(showCps.getBoolean() ? fMono : fBody, lLabel, x, nextY, halfW, 20, Mouse.isButtonDown(0), alpha, pressedBg);
            drawKey(showCps.getBoolean() ? fMono : fBody, rLabel, x + halfW + gap, nextY, halfW, 20, Mouse.isButtonDown(1), alpha, pressedBg);
            nextY += 22;
        }

        if (showSpace.getBoolean()) {
            boolean jumping = KeybindUtil.isKeyBindDown(gs.keyBindJump);
            int top = jumping ? ColorUtil.withAlpha(pressedBg, alpha * 0.92f) : ColorUtil.withAlpha(0x141422, alpha * 0.84f);
            int bot = jumping ? ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, alpha * 0.92f) : ColorUtil.withAlpha(0x0B0B14, alpha * 0.88f);
            int border = jumping ? ColorUtil.withAlpha(ColorUtil.ACCENT_SOFT, alpha) : ColorUtil.withAlpha(0xFFFFFF, alpha * 0.11f);
            if (jumping) {
                RoundedShader.drawGlow(x, nextY, fullW, 12, 4.5f, 4.0f, ColorUtil.withAlpha(pressedBg, 0.45f * alpha));
            }
            RoundedShader.drawRoundedGradientBorder(x, nextY, fullW, 12, 4.5f, top, bot, 0.9f, border);
            int barColor = jumping ? 0xFFFFFFFF : ColorUtil.withAlpha(ColorUtil.TEXT_PRIMARY, Math.max(0.5f, alpha));
            RoundedShader.drawRounded(x + fullW * 0.5f - 14.0f, nextY + 5.0f, 28.0f, 2.0f, 1.0f, barColor);
        }
    }

    private void drawKey(KomaFontRenderer font, String label, int x, int y, int w, int h, boolean pressed, float alpha, int pressedRgb) {
        int top = pressed ? ColorUtil.withAlpha(pressedRgb, alpha * 0.92f) : ColorUtil.withAlpha(0x151524, alpha * 0.84f);
        int bot = pressed ? ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, alpha * 0.92f) : ColorUtil.withAlpha(0x0B0B14, alpha * 0.88f);
        int border = pressed ? ColorUtil.withAlpha(ColorUtil.ACCENT_SOFT, alpha) : ColorUtil.withAlpha(0xFFFFFF, alpha * 0.11f);
        if (pressed) {
            RoundedShader.drawGlow(x, y, w, h, 5.5f, 5.0f, ColorUtil.withAlpha(pressedRgb, 0.42f * alpha));
        }
        RoundedShader.drawRoundedGradientBorder(x, y, w, h, 5.5f, top, bot, 0.9f, border);

        int textColor = pressed ? 0xFFFFFFFF : ColorUtil.withAlpha(ColorUtil.TEXT_PRIMARY, Math.max(0.5f, alpha));
        font.drawCenteredStringWithShadow(label, x + w * 0.5f, y + (h - font.getHeight()) * 0.5f + 0.5f, textColor);
    }
}
