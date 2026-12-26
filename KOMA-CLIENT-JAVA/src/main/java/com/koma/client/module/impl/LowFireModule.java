package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Lowers or hides the giant first-person fire overlay for clean PvP visibility.
 */
public class LowFireModule extends Module {
    public final ModuleSetting mode = addSetting(ModuleSetting.mode("mode", "Mode", 0, "Lower", "Hidden"));
    public final ModuleSetting offset = addSetting(ModuleSetting.number("offset", "Height Offset", 0.35f, 0.1f, 0.65f, 0.05f, ""));

    public LowFireModule() {
        super("low_fire", "Low Fire", ModuleCategory.VISUALS, "Reduces or hides first-person fire overlay.", true, 0);
    }

    @SubscribeEvent
    public void onFireOverlay(RenderBlockOverlayEvent event) {
        if (!isEnabled() || event.overlayType != RenderBlockOverlayEvent.OverlayType.FIRE) return;
        if (mode.getModeIndex() == 1) {
            event.setCanceled(true);
        } else {
            GlStateManager.translate(0.0F, -offset.getNumber(), 0.0F);
        }
    }
}
