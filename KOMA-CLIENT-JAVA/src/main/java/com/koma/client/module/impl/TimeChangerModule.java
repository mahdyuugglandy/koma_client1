package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Overrides client-side sky time visually without modifying server state.
 */
public class TimeChangerModule extends Module {
    public final ModuleSetting preset = addSetting(ModuleSetting.mode("time", "Time of Day", 0, "Day", "Sunset", "Night", "Midnight"));

    public TimeChangerModule() {
        super("time_changer", "Time Changer", ModuleCategory.VISUALS, "Client-side sky time override.", false, 0);
    }

    @SubscribeEvent
    public void onTick(TickEvent.RenderTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return;

        long target = 6000L;
        String mode = preset.getMode();
        if ("Sunset".equals(mode)) target = 12800L;
        else if ("Night".equals(mode)) target = 15500L;
        else if ("Midnight".equals(mode)) target = 18000L;

        mc.theWorld.setWorldTime(target);
    }
}
