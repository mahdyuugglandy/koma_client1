package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;

public class MemoryHUDModule extends Module {
    public final ModuleSetting showPercent = addSetting(ModuleSetting.bool("pct", "Show Percent", true));
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public MemoryHUDModule() {
        super("memory_hud", "Memory HUD", ModuleCategory.HUD, "Displays JVM RAM usage in real time.", false, 0);
    }

    public String getDisplayText() {
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        long maxMb = Math.max(1L, rt.maxMemory() / (1024L * 1024L));
        if (showPercent.getBoolean()) {
            return "RAM: " + ((usedMb * 100L) / maxMb) + "%";
        }
        return "RAM: " + usedMb + "/" + maxMb + "MB";
    }
}
