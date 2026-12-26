package com.koma.client.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gson-serializable configuration structure saved under config/koma/profiles/.
 */
public class ClientConfig {
    public String version = "4.0.0";
    public String profileName = "default_profile";
    public String language = "en";
    public int themeIndex = 0;
    public boolean enable3dPanel = false;
    public List<String> favorites = new ArrayList<String>();

    public PerformanceData performance = new PerformanceData();
    public Map<String, ModuleData> modules = new HashMap<String, ModuleData>();
    public Map<String, HudData> hud = new HashMap<String, HudData>();

    public static class PerformanceData {
        public String preset = "MEDIUM";
        public int renderDistance = 10;
        public int maxFps = 260;
        public int particleSetting = 1;
        public int ambientOcclusion = 1;
        public boolean useVbos = true;
        public boolean fastGraphics = true;
        public boolean entityShadows = false;
        public int cloudsMode = 0;
        public int mipmapLevels = 2;
        public boolean guiAnimations = true;
        public boolean showPerfOverlay = false;
    }

    public static class ModuleData {
        public boolean enabled;
        public int keyCode;
        public Map<String, String> settings = new HashMap<String, String>();
    }

    public static class HudData {
        public float xPercent;
        public float yPercent;
        public float scale;
        public float opacity;
        public boolean visible;
    }
}
