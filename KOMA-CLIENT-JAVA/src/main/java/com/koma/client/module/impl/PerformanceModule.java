package com.koma.client.module.impl;

import com.koma.client.KomaClient;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.perf.PerformanceManager;
import net.minecraft.client.Minecraft;

/**
 * Exposes KOMA performance optimizations directly inside ClickGUI and applies
 * them to Minecraft's GameSettings safely when synced.
 */
public class PerformanceModule extends Module {
    public final ModuleSetting renderDistance = addSetting(ModuleSetting.number("rd", "Render Distance", 10, 2, 32, 1, " ch"));
    public final ModuleSetting maxFps = addSetting(ModuleSetting.number("max_fps", "Max FPS Cap", 260, 30, 260, 10, ""));
    public final ModuleSetting particles = addSetting(ModuleSetting.mode("particles", "Particles", 1, "All", "Decreased", "Minimal"));
    public final ModuleSetting smoothLighting = addSetting(ModuleSetting.mode("ao", "Smooth Lighting", 1, "Off", "Minimum", "Maximum"));
    public final ModuleSetting useVbos = addSetting(ModuleSetting.bool("vbos", "Use VBOs", true));
    public final ModuleSetting fastGraphics = addSetting(ModuleSetting.bool("fast_gfx", "Fast Graphics", true));
    public final ModuleSetting entityShadows = addSetting(ModuleSetting.bool("shadows", "Entity Shadows", false));
    public final ModuleSetting clouds = addSetting(ModuleSetting.mode("clouds", "Clouds", 0, "Off", "Fast", "Fancy"));
    public final ModuleSetting showDashboard = addSetting(ModuleSetting.bool("overlay", "Perf Overlay", false));

    public PerformanceModule() {
        super("performance", "Performance", ModuleCategory.PERFORMANCE, "FPS, chunk, particle, and memory options.", true, 0);
    }

    public void syncToManager() {
        PerformanceManager pm = KomaClient.INSTANCE.performanceManager;
        pm.renderDistance = renderDistance.getInt();
        pm.maxFps = maxFps.getInt();
        pm.particleSetting = "All".equals(particles.getMode()) ? 0 : ("Decreased".equals(particles.getMode()) ? 1 : 2);
        pm.ambientOcclusion = "Off".equals(smoothLighting.getMode()) ? 0 : ("Minimum".equals(smoothLighting.getMode()) ? 1 : 2);
        pm.useVbos = useVbos.getBoolean();
        pm.fastGraphics = fastGraphics.getBoolean();
        pm.entityShadows = entityShadows.getBoolean();
        pm.cloudsMode = "Off".equals(clouds.getMode()) ? 0 : ("Fast".equals(clouds.getMode()) ? 1 : 2);
        pm.showPerfOverlay = showDashboard.getBoolean();
        pm.applyToGameSettings(Minecraft.getMinecraft().gameSettings);
    }

    public void pullFromManager() {
        PerformanceManager pm = KomaClient.INSTANCE.performanceManager;
        renderDistance.setNumber(pm.renderDistance);
        maxFps.setNumber(pm.maxFps);
        particles.deserialize(Integer.toString(pm.particleSetting));
        smoothLighting.deserialize(Integer.toString(pm.ambientOcclusion));
        useVbos.setBoolean(pm.useVbos);
        fastGraphics.setBoolean(pm.fastGraphics);
        entityShadows.setBoolean(pm.entityShadows);
        clouds.deserialize(Integer.toString(pm.cloudsMode));
        showDashboard.setBoolean(pm.showPerfOverlay);
    }
}
