package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;

/**
 * Measures real-time horizontal player movement speed in blocks per second (BPS).
 */
public class SpeedHUDModule extends Module {
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public SpeedHUDModule() {
        super("speed_hud", "Speed HUD", ModuleCategory.HUD, "Displays live movement speed in blocks/sec.", false, 0);
    }

    public String getDisplayText() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return "0.00 BPS";
        double dx = mc.thePlayer.posX - mc.thePlayer.prevPosX;
        double dz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
        double bps = Math.sqrt(dx * dx + dz * dz) * 20.0;
        return String.format("%.2f BPS", bps);
    }
}
