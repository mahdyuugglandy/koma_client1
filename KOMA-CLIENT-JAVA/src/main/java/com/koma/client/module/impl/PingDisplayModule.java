package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;

/**
 * Displays multiplayer ping reported by NetworkPlayerInfo.getResponseTime().
 */
public class PingDisplayModule extends Module {
    public final ModuleSetting dynamicColor = addSetting(ModuleSetting.bool("dyn_color", "Latency Color", true));
    public final ModuleSetting drawBackground = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public PingDisplayModule() {
        super("ping_display", "Ping Display", ModuleCategory.HUD, "Shows multiplayer server latency in ms.", true, 0);
    }

    public int getPingMs() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isSingleplayer() || mc.thePlayer == null || mc.getNetHandler() == null) {
            return 0;
        }
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        return info != null ? Math.max(0, info.getResponseTime()) : 0;
    }

    public int getDisplayColor(int ping) {
        if (!dynamicColor.getBoolean()) return ColorUtil.TEXT_PRIMARY;
        if (ping < 60) return ColorUtil.ACCENT_SOFT;
        if (ping < 130) return ColorUtil.STATUS_WARN;
        return ColorUtil.STATUS_ERROR;
    }

    public String getDisplayText() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isSingleplayer()) {
            return "SP · 0 ms";
        }
        return getPingMs() + " ms";
    }
}
