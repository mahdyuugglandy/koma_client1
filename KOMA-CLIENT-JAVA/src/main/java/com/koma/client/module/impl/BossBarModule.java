package com.koma.client.module.impl;

import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.boss.BossStatus;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Restyles the vanilla boss health bar with an SDF glass track, glowing royal violet fill, and Outfit/DM Sans typography.
 */
public class BossBarModule extends Module {
    public final ModuleSetting showBar = addSetting(ModuleSetting.bool("bar", "Show Health Bar", true));
    public final ModuleSetting showText = addSetting(ModuleSetting.bool("text", "Show Title", true));
    public final ModuleSetting fillColor = addSetting(ModuleSetting.color("color", "Bar Color", 0,
            ColorUtil.ACCENT_PURPLE, ColorUtil.ACCENT_VIOLET, 0xFFEF4444, 0xFF38BDF8));

    public BossBarModule() {
        super("boss_bar", "Boss Bar", ModuleCategory.INTERFACE, "Customizes boss health bar style.", true, 0);
    }

    @SubscribeEvent
    public void onBossBar(RenderGameOverlayEvent.Pre event) {
        if (!isEnabled() || event.type != RenderGameOverlayEvent.ElementType.BOSSHEALTH) return;
        event.setCanceled(true);
        if (BossStatus.bossName == null || BossStatus.statusBarTime <= 0) return;

        ScaledResolution sr = event.resolution;
        int width = 186;
        int x = (sr.getScaledWidth() - width) / 2;
        int y = 16;

        if (showText.getBoolean()) {
            KomaFontRenderer fBody = KomaFonts.body();
            fBody.drawCenteredStringWithShadow(BossStatus.bossName, sr.getScaledWidth() * 0.5f, y - 12.0f, ColorUtil.TEXT_PRIMARY);
        }

        if (showBar.getBoolean()) {
            RoundedShader.drawRoundedBorder(x, y, width, 7.0f, 3.5f, 0xD80D0D16, 0.9f, ColorUtil.withAlpha(0xFFFFFF, 0.14f));
            float scale = Math.max(0.0f, Math.min(1.0f, BossStatus.healthScale));
            float filled = (width - 2.0f) * scale;
            if (filled > 1.5f) {
                RoundedShader.drawGlow(x + 1.0f, y + 1.0f, filled, 5.0f, 2.5f, 4.0f, ColorUtil.withAlpha(fillColor.getColor(), 0.42f));
                RoundedShader.drawRoundedGradientBorder(x + 1.0f, y + 1.0f, filled, 5.0f, 2.5f,
                        ColorUtil.ACCENT_SOFT, fillColor.getColor(), 0.0f, 0);
            }
        }
    }
}
