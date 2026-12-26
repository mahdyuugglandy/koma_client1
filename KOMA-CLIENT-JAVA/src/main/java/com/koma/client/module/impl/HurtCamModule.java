package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Dampens or removes the camera roll shake when taking damage.
 */
public class HurtCamModule extends Module {
    public final ModuleSetting strength = addSetting(ModuleSetting.number("strength", "Shake Amount", 0.20f, 0.0f, 1.0f, 0.05f, ""));

    public HurtCamModule() {
        super("hurt_cam", "No Hurt Cam", ModuleCategory.VISUALS, "Reduces or removes screen shake when hit.", false, 0);
    }

    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.thePlayer.hurtTime <= 0) return;
        float k = strength.getNumber();
        event.roll *= k;
    }
}
