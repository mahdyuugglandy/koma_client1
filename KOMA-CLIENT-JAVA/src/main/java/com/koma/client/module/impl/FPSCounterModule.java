package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;

/**
 * Displays live FPS with string caching so no String object is allocated
 * on frames where Minecraft.getDebugFPS() has not changed.
 */
public class FPSCounterModule extends Module {
    public final ModuleSetting showSuffix = addSetting(ModuleSetting.bool("suffix", "Show Suffix", true));
    public final ModuleSetting drawBackground = addSetting(ModuleSetting.bool("bg", "Background Box", true));
    public final ModuleSetting textColor = addSetting(ModuleSetting.color("color", "Text Color", 0,
            ColorUtil.TEXT_PRIMARY, ColorUtil.ACCENT_SOFT, 0xFF4ADE80, 0xFFFFFFFF));

    private int lastFps = -1;
    private boolean lastSuffix = true;
    private String cachedText = "0 FPS";

    public FPSCounterModule() {
        super("fps_counter", "FPS Counter", ModuleCategory.HUD, "Displays current frames per second.", true, 0);
    }

    public String getDisplayText() {
        int fps = Minecraft.getDebugFPS();
        boolean suffix = showSuffix.getBoolean();
        if (fps != lastFps || suffix != lastSuffix) {
            lastFps = fps;
            lastSuffix = suffix;
            cachedText = suffix ? (fps + " FPS") : Integer.toString(fps);
        }
        return cachedText;
    }
}
