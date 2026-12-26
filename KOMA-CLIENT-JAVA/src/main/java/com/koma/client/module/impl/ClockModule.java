package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ClockModule extends Module {
    private static final SimpleDateFormat FMT_SHORT = new SimpleDateFormat("HH:mm");
    private static final SimpleDateFormat FMT_SEC = new SimpleDateFormat("HH:mm:ss");

    public final ModuleSetting showSeconds = addSetting(ModuleSetting.bool("seconds", "Show Seconds", false));
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    private long lastUpdateSec = -1L;
    private String cached = "00:00";

    public ClockModule() {
        super("clock", "Clock", ModuleCategory.HUD, "Shows your local real-world time.", false, 0);
    }

    public String getDisplayText() {
        long sec = System.currentTimeMillis() / 1000L;
        if (sec != lastUpdateSec) {
            lastUpdateSec = sec;
            cached = (showSeconds.getBoolean() ? FMT_SEC : FMT_SHORT).format(new Date());
        }
        return cached;
    }
}
