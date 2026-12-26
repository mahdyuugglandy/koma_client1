package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Floating 3D world-space damage numbers rendered cleanly above hit entities.
 */
public class DamageIndicatorsModule extends Module {
    private static final class FloatingDmg {
        double x, y, z;
        final String text;
        final int color;
        final long startMs;

        FloatingDmg(double x, double y, double z, String text, int color) {
            this.x = x; this.y = y; this.z = z;
            this.text = text; this.color = color;
            this.startMs = System.currentTimeMillis();
        }
    }

    public final ModuleSetting showHeart = addSetting(ModuleSetting.bool("heart", "Show Heart Icon", true));
    private final List<FloatingDmg> indicators = new ArrayList<FloatingDmg>();

    public DamageIndicatorsModule() {
        super("damage_indicators", "Damage Indicators", ModuleCategory.COMBAT,
                "Shows floating damage numbers above hit entities.", false, 0);
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!isEnabled() || event.entityLiving == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || event.entityLiving == mc.thePlayer) return;
        EntityLivingBase e = event.entityLiving;
        if (mc.thePlayer.getDistanceToEntity(e) > 28.0f) return;

        float dmg = event.ammount;
        if (dmg <= 0.05f) return;
        String label = String.format("-%.1f", dmg) + (showHeart.getBoolean() ? " \u2764" : "");
        int col = dmg >= 6.0f ? 0xFFF87171 : (dmg >= 3.0f ? 0xFFFBBF24 : 0xFFE2E8F0);
        synchronized (indicators) {
            if (indicators.size() > 24) indicators.remove(0);
            indicators.add(new FloatingDmg(
                    e.posX + (Math.random() - 0.5) * 0.4,
                    e.posY + e.height + 0.35,
                    e.posZ + (Math.random() - 0.5) * 0.4,
                    label, col));
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        RenderManager rm = mc.getRenderManager();
        FontRenderer fr = mc.fontRendererObj;
        long now = System.currentTimeMillis();

        synchronized (indicators) {
            if (indicators.isEmpty()) return;
            Iterator<FloatingDmg> it = indicators.iterator();
            while (it.hasNext()) {
                FloatingDmg d = it.next();
                long age = now - d.startMs;
                if (age > 950L) {
                    it.remove();
                    continue;
                }
                float t = age / 950.0f;
                double rx = d.x - rm.viewerPosX;
                double ry = (d.y + t * 0.85) - rm.viewerPosY;
                double rz = d.z - rm.viewerPosZ;

                GlStateManager.pushMatrix();
                GlStateManager.translate(rx, ry, rz);
                GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(rm.playerViewX, 1.0F, 0.0F, 0.0F);
                float scale = -0.025f * (1.0f - t * 0.25f);
                GlStateManager.scale(scale, scale, scale);
                GlStateManager.disableLighting();
                GlStateManager.disableDepth();
                GlStateManager.enableBlend();
                int tw = fr.getStringWidth(d.text);
                fr.drawStringWithShadow(d.text, -tw / 2, 0, d.color);
                GlStateManager.enableDepth();
                GlStateManager.enableLighting();
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
        }
    }
}
