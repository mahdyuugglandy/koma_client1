package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;

/**
 * Displays elapsed session playtime (HH:MM:SS).
 */
public class SessionTimerModule extends Module {
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));
    private final long startedMs = System.currentTimeMillis();

    public SessionTimerModule() {
        super("session_timer", "Session Timer", ModuleCategory.HUD, "Tracks how long you have been playing.", false, 0);
    }

    public String getDisplayText() {
        long sec = Math.max(0L, (System.currentTimeMillis() - startedMs) / 1000L);
        long h = sec / 3600L;
        long m = (sec % 3600L) / 60L;
        long s = sec % 60L;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
    }
}
