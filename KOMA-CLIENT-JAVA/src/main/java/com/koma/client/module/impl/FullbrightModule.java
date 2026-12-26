package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Cleanly boosts GameSettings.gammaSetting for bright PvP visibility
 * and restores the original gamma value when disabled.
 */
public class FullbrightModule extends Module {
    private Float savedGamma = null;

    public FullbrightModule() {
        super("fullbright", "Fullbright", ModuleCategory.VISUALS, "Brightens dark caves and night arenas.", false, 0);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;
        if (savedGamma == null) {
            savedGamma = mc.gameSettings.gammaSetting;
        }
        mc.gameSettings.gammaSetting = 100.0f;
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null && savedGamma != null) {
            mc.gameSettings.gammaSetting = savedGamma;
            savedGamma = null;
        }
    }
}
