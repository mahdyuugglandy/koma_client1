package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;

/**
 * Cleanly disables camera view bobbing while enabled and restores previous preference on disable.
 */
public class NoBobModule extends Module {
    private Boolean savedBob = null;

    public NoBobModule() {
        super("no_bob", "No View Bob", ModuleCategory.VISUALS, "Keeps your camera completely steady.", false, 0);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) {
            savedBob = mc.gameSettings.viewBobbing;
            mc.gameSettings.viewBobbing = false;
        }
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null && savedBob != null) {
            mc.gameSettings.viewBobbing = savedBob;
            savedBob = null;
        }
    }
}
