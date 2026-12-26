package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;

/**
 * Displays live player food saturation level.
 */
public class SaturationHUDModule extends Module {
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public SaturationHUDModule() {
        super("saturation_hud", "Saturation", ModuleCategory.HUD, "Shows live food saturation value.", false, 0);
    }

    public String getDisplayText() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return "SAT: 0.0";
        return String.format("SAT: %.1f", mc.thePlayer.getFoodStats().getSaturationLevel());
    }
}
