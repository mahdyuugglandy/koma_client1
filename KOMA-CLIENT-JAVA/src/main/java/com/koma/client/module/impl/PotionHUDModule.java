package com.koma.client.module.impl;

import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.Collection;

/**
 * Displays active potion effects with SDF glass pills, DM Sans names, and JetBrains Mono durations.
 */
public class PotionHUDModule extends Module {
    public final ModuleSetting showBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));
    public final ModuleSetting showAmp = addSetting(ModuleSetting.bool("amp", "Show Level", true));
    public final ModuleSetting blinkSec = addSetting(ModuleSetting.number("blink", "Blink Under", 10, 0, 30, 1, "s"));

    private final StringBuilder sb = new StringBuilder(48);

    public PotionHUDModule() {
        super("potion_hud", "Potion HUD", ModuleCategory.HUD, "Lists active potion effects and durations.", true, 0);
    }

    public void render(int x, int y, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;

        Collection<PotionEffect> effects = mc.thePlayer.getActivePotionEffects();
        if (effects.isEmpty()) return;

        KomaFontRenderer body = KomaFonts.body();
        KomaFontRenderer mono = KomaFonts.mono();
        int rowY = y;
        int threshold = blinkSec.getInt();

        for (PotionEffect effect : effects) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion == null) continue;

            sb.setLength(0);
            sb.append(I18n.format(potion.getName()));
            if (showAmp.getBoolean() && effect.getAmplifier() > 0) {
                sb.append(' ').append(effect.getAmplifier() + 1);
            }
            String duration = Potion.getDurationString(effect);
            String title = sb.toString();
            float tw = body.getStringWidth(title) + mono.getStringWidth(duration) + 20.0f;

            if (showBg.getBoolean()) {
                RoundedShader.drawRoundedGradientBorder(x, rowY, tw, 15.0f, 5.0f,
                        ColorUtil.withAlpha(0x131320, alpha * 0.84f),
                        ColorUtil.withAlpha(0x0B0B14, alpha * 0.88f),
                        0.9f, ColorUtil.withAlpha(0xFFFFFF, alpha * 0.10f));
            }

            int seconds = effect.getDuration() / 20;
            boolean blinking = threshold > 0 && seconds <= threshold && (mc.theWorld.getTotalWorldTime() % 10L < 5L);
            if (!blinking) {
                body.drawStringWithShadow(title, x + 6.0f, rowY + (15.0f - body.getHeight()) * 0.5f + 0.5f,
                        ColorUtil.withAlpha(ColorUtil.ACCENT_SOFT, Math.max(0.5f, alpha)));
                mono.drawStringWithShadow(duration, x + tw - mono.getStringWidth(duration) - 6.0f,
                        rowY + (15.0f - mono.getHeight()) * 0.5f + 0.5f,
                        ColorUtil.withAlpha(ColorUtil.TEXT_MUTED, Math.max(0.5f, alpha)));
            }
            rowY += 17;
        }
    }
}
