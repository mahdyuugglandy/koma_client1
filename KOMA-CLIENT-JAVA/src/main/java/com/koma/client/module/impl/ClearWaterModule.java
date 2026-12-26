package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.block.material.Material;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Clears underwater and lava fog smoothly for clean visibility.
 */
public class ClearWaterModule extends Module {
    public final ModuleSetting waterDensity = addSetting(ModuleSetting.number("water", "Water Fog", 0.004f, 0.0f, 0.05f, 0.002f, ""));
    public final ModuleSetting clearLava = addSetting(ModuleSetting.bool("lava", "Clear Lava Fog", true));

    public ClearWaterModule() {
        super("clear_water", "Clear Water", ModuleCategory.VISUALS, "Reduces underwater and lava fog density.", true, 0);
    }

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (!isEnabled() || event.block == null) return;
        Material mat = event.block.getMaterial();
        if (mat == Material.water) {
            event.density = waterDensity.getNumber();
            event.setCanceled(true);
        } else if (mat == Material.lava && clearLava.getBoolean()) {
            event.density = 0.02f;
            event.setCanceled(true);
        }
    }
}
