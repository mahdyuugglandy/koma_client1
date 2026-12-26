package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Displays exact distance in blocks between player eye position and last hit entity.
 */
public class ReachDisplayModule extends Module {
    public final ModuleSetting timeoutSec = addSetting(ModuleSetting.number("timeout", "Reset Delay", 3.0f, 1.0f, 8.0f, 0.5f, "s"));
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    private double lastReach = 0.0D;
    private long lastHitMs = 0L;

    public ReachDisplayModule() {
        super("reach_display", "Reach Display", ModuleCategory.COMBAT, "Shows distance of your last melee hit.", true, 0);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || event.entityPlayer != mc.thePlayer || event.target == null) return;
        if (mc.objectMouseOver != null && mc.objectMouseOver.hitVec != null) {
            Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
            lastReach = eyes.distanceTo(mc.objectMouseOver.hitVec);
        } else {
            lastReach = mc.thePlayer.getDistanceToEntity(event.target);
        }
        lastHitMs = System.currentTimeMillis();
    }

    public String getDisplayText() {
        if (lastHitMs == 0L || (System.currentTimeMillis() - lastHitMs) > (long) (timeoutSec.getNumber() * 1000.0f)) {
            return "0.00 blocks";
        }
        return String.format("%.2f blocks", Math.min(6.0D, lastReach));
    }
}
