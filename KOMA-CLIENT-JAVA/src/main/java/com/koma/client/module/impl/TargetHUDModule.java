package com.koma.client.module.impl;

import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Sleek Target HUD displaying the last attacked enemy's name, smooth draining HP bar,
 * HP numbers, distance, and Winning / Losing indicator.
 */
public class TargetHUDModule extends Module {
    public final ModuleSetting duration = addSetting(ModuleSetting.number("dur", "Hide Delay", 4.5f, 1.5f, 10.0f, 0.5f, "s"));
    public final ModuleSetting showDist = addSetting(ModuleSetting.bool("dist", "Show Distance", true));

    private EntityLivingBase target = null;
    private long lastHitMs = 0L;
    private float smoothHp = 20.0f;

    public TargetHUDModule() {
        super("target_hud", "Target HUD", ModuleCategory.COMBAT, "Shows attacked target's health bar, distance, and status.", true, 0);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && event.entityPlayer == mc.thePlayer && event.target instanceof EntityLivingBase) {
            EntityLivingBase hit = (EntityLivingBase) event.target;
            if (target != hit) {
                smoothHp = hit.getHealth();
                target = hit;
            }
            lastHitMs = System.currentTimeMillis();
        }
    }

    public void render(int x, int y, float alpha, boolean preview) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        EntityLivingBase cur = target;
        boolean valid = cur != null && !cur.isDead && (System.currentTimeMillis() - lastHitMs) < (duration.getNumber() * 1000.0f);
        if (!valid && !preview) return;

        String name = valid ? cur.getName() : "Target Preview";
        float hp = valid ? Math.max(0.0f, cur.getHealth()) : 14.5f;
        float maxHp = valid ? Math.max(1.0f, cur.getMaxHealth()) : 20.0f;
        float dist = valid ? mc.thePlayer.getDistanceToEntity(cur) : 3.2f;
        boolean winning = mc.thePlayer.getHealth() >= hp;

        smoothHp += (hp - smoothHp) * 0.14f;
        float ratio = Math.max(0.0f, Math.min(1.0f, smoothHp / maxHp));

        float w = 138.0f;
        float h = 38.0f;
        RoundedShader.drawGlow(x, y, w, h, 8.0f, 7.0f, ColorUtil.withAlpha(0x000000, 0.36f * alpha));
        RoundedShader.drawRoundedGradientBorder(x, y, w, h, 8.0f,
                ColorUtil.withAlpha(0x111827, 0.90f * alpha),
                ColorUtil.withAlpha(0x0B0F18, 0.94f * alpha),
                1.0f, ColorUtil.withAlpha(winning ? 0xFF34D399 : 0xFFF87171, 0.55f * alpha));

        KomaFontRenderer fBody = KomaFonts.body();
        KomaFontRenderer fMono = KomaFonts.mono();
        KomaFontRenderer fSmall = KomaFonts.small();

        if (name.length() > 14) name = name.substring(0, 13) + "..";
        fBody.drawString(name, x + 8.0f, y + 6.0f, ColorUtil.withAlpha(0xFFFFFFFF, alpha));

        String badge = winning ? "WIN" : "LOW";
        fSmall.drawRightString(badge, x + w - 8.0f, y + 7.0f,
                ColorUtil.withAlpha(winning ? 0xFF34D399 : 0xFFF87171, alpha));

        String hpTxt = String.format("%.1f HP", hp) + (showDist.getBoolean() ? String.format("  ·  %.1fm", dist) : "");
        fMono.drawString(hpTxt, x + 8.0f, y + 18.0f, ColorUtil.withAlpha(ColorUtil.TEXT_MUTED, alpha));

        // Smooth health bar track & fill
        float bx = x + 8.0f;
        float by = y + h - 9.0f;
        float bw = w - 16.0f;
        RoundedShader.drawRounded(bx, by, bw, 4.5f, 2.25f, ColorUtil.withAlpha(0x1E293B, alpha));
        int fillA = ratio > 0.5f ? 0xFF34D399 : (ratio > 0.25f ? 0xFFFBBF24 : 0xFFEF4444);
        if (ratio > 0.01f) {
            RoundedShader.drawRounded(bx, by, Math.max(4.5f, bw * ratio), 4.5f, 2.25f, ColorUtil.withAlpha(fillA, alpha));
        }
    }
}
