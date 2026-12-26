package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;

/**
 * Saves current player position as a waypoint and shows live distance in blocks.
 */
public class WaypointsModule extends Module {
    public final ModuleSetting setHere = addSetting(ModuleSetting.bool("save_here", "Pin Current Pos", false));
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    private boolean hasPin = false;
    private double pinX, pinY, pinZ;

    public WaypointsModule() {
        super("waypoints", "Waypoint", ModuleCategory.HUD, "Tracks distance to a pinned coordinate.", false, 0);
    }

    public String getDisplayText() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return "No Waypoint";
        if (setHere.getBoolean()) {
            pinX = mc.thePlayer.posX;
            pinY = mc.thePlayer.posY;
            pinZ = mc.thePlayer.posZ;
            hasPin = true;
            setHere.setBoolean(false);
        }
        if (!hasPin) return "Pin in ClickGUI";
        double dx = mc.thePlayer.posX - pinX;
        double dy = mc.thePlayer.posY - pinY;
        double dz = mc.thePlayer.posZ - pinZ;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return String.format("WP: %.0fm (%d,%d)", dist, Math.round(pinX), Math.round(pinZ));
    }
}
