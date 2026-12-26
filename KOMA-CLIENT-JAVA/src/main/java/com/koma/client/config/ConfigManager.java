package com.koma.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.koma.client.KomaClient;
import com.koma.client.hud.HudElement;
import com.koma.client.hud.HudManager;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleManager;
import com.koma.client.module.ModuleSetting;
import com.koma.client.perf.PerformanceManager;
import com.koma.client.perf.PerformancePreset;
import com.koma.client.util.ColorUtil;
import com.koma.client.util.I18nKoma;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Map;

/**
 * Atomic JSON configuration manager supporting multi-profile switching
 * (default, pvp, bedwars, fps_boost), validation, and safe corruption recovery.
 */
public class ConfigManager {
    public static final String[] BUILTIN_PROFILES = new String[] {
        "default_profile", "ranked_pvp", "bedwars", "fps_boost"
    };

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final File profilesDir;
    private String activeProfile = "default_profile";

    public ConfigManager(File forgeConfigDir) {
        File komaDir = new File(forgeConfigDir, "koma");
        this.profilesDir = new File(komaDir, "profiles");
        if (!profilesDir.exists()) {
            profilesDir.mkdirs();
        }
    }

    public String getActiveProfile() {
        return activeProfile;
    }

    public void switchProfile(String profileName, ModuleManager modules, HudManager hud, PerformanceManager perf) {
        save(modules, hud, perf);
        this.activeProfile = profileName;
        load(modules, hud, perf);
        perf.applyToGameSettings(net.minecraft.client.Minecraft.getMinecraft().gameSettings);
    }

    public void cycleProfile(ModuleManager modules, HudManager hud, PerformanceManager perf) {
        int idx = 0;
        for (int i = 0; i < BUILTIN_PROFILES.length; i++) {
            if (BUILTIN_PROFILES[i].equals(activeProfile)) {
                idx = i;
                break;
            }
        }
        String next = BUILTIN_PROFILES[(idx + 1) % BUILTIN_PROFILES.length];
        switchProfile(next, modules, hud, perf);
    }

    public File getProfileFile(String name) {
        String safe = name.replaceAll("[^a-zA-Z0-9_-]", "_");
        return new File(profilesDir, safe + ".json");
    }

    public void load(ModuleManager modules, HudManager hud, PerformanceManager perf) {
        File file = getProfileFile(activeProfile);
        if (!file.exists()) {
            save(modules, hud, perf);
            return;
        }
        Reader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            ClientConfig cfg = GSON.fromJson(reader, ClientConfig.class);
            if (cfg == null) throw new IOException("Empty config JSON");

            ColorUtil.setThemeIndex(cfg.themeIndex);
            I18nKoma.setLanguage(cfg.language);
            KomaClient.INSTANCE.setFavorites(cfg.favorites);
            KomaClient.INSTANCE.enable3dPanel = false;

            if (cfg.performance != null) {
                try {
                    perf.preset = PerformancePreset.valueOf(cfg.performance.preset);
                } catch (Exception ignored) {
                    perf.preset = PerformancePreset.MEDIUM;
                }
                perf.renderDistance = Math.max(2, Math.min(32, cfg.performance.renderDistance));
                perf.maxFps = Math.max(10, Math.min(260, cfg.performance.maxFps));
                perf.particleSetting = Math.max(0, Math.min(2, cfg.performance.particleSetting));
                perf.ambientOcclusion = Math.max(0, Math.min(2, cfg.performance.ambientOcclusion));
                perf.useVbos = cfg.performance.useVbos;
                perf.fastGraphics = cfg.performance.fastGraphics;
                perf.entityShadows = cfg.performance.entityShadows;
                perf.cloudsMode = Math.max(0, Math.min(2, cfg.performance.cloudsMode));
                perf.mipmapLevels = Math.max(0, Math.min(4, cfg.performance.mipmapLevels));
                perf.guiAnimations = cfg.performance.guiAnimations;
                perf.showPerfOverlay = cfg.performance.showPerfOverlay;
            }

            if (cfg.modules != null) {
                for (Map.Entry<String, ClientConfig.ModuleData> entry : cfg.modules.entrySet()) {
                    Module mod = modules.getById(entry.getKey());
                    ClientConfig.ModuleData data = entry.getValue();
                    if (mod == null || data == null) continue;
                    mod.setEnabled(data.enabled);
                    mod.setKeyCode(data.keyCode);
                    if (data.settings != null) {
                        for (ModuleSetting setting : mod.getSettings()) {
                            String raw = data.settings.get(setting.getId());
                            if (raw != null) setting.deserialize(raw);
                        }
                    }
                }
            }

            if (cfg.hud != null) {
                for (Map.Entry<String, ClientConfig.HudData> entry : cfg.hud.entrySet()) {
                    HudElement el = hud.getElement(entry.getKey());
                    ClientConfig.HudData data = entry.getValue();
                    if (el == null || data == null) continue;
                    el.xPercent = Math.max(0.0f, Math.min(96.0f, data.xPercent));
                    el.yPercent = Math.max(0.0f, Math.min(96.0f, data.yPercent));
                    el.scale = Math.max(0.5f, Math.min(2.0f, data.scale));
                    el.opacity = Math.max(0.15f, Math.min(1.0f, data.opacity));
                    el.visible = data.visible;
                }
            }
        } catch (Exception ex) {
            KomaClient.LOGGER.warn("Failed to load '{}', backing up and restoring defaults.", file.getName(), ex);
            File backup = new File(profilesDir, activeProfile + ".corrupt.bak");
            file.renameTo(backup);
            save(modules, hud, perf);
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException ignored) {}
            }
        }
    }

    public void save(ModuleManager modules, HudManager hud, PerformanceManager perf) {
        ClientConfig cfg = new ClientConfig();
        cfg.version = KomaClient.VERSION;
        cfg.profileName = activeProfile;
        cfg.language = I18nKoma.getLanguage();
        cfg.themeIndex = ColorUtil.getThemeIndex();
        cfg.enable3dPanel = false;
        cfg.favorites.addAll(KomaClient.INSTANCE.getFavorites());

        cfg.performance.preset = perf.preset.name();
        cfg.performance.renderDistance = perf.renderDistance;
        cfg.performance.maxFps = perf.maxFps;
        cfg.performance.particleSetting = perf.particleSetting;
        cfg.performance.ambientOcclusion = perf.ambientOcclusion;
        cfg.performance.useVbos = perf.useVbos;
        cfg.performance.fastGraphics = perf.fastGraphics;
        cfg.performance.entityShadows = perf.entityShadows;
        cfg.performance.cloudsMode = perf.cloudsMode;
        cfg.performance.mipmapLevels = perf.mipmapLevels;
        cfg.performance.guiAnimations = perf.guiAnimations;
        cfg.performance.showPerfOverlay = perf.showPerfOverlay;

        for (Module m : modules.getModules()) {
            ClientConfig.ModuleData md = new ClientConfig.ModuleData();
            md.enabled = m.isEnabled();
            md.keyCode = m.getKeyCode();
            for (ModuleSetting setting : m.getSettings()) {
                md.settings.put(setting.getId(), setting.serialize());
            }
            cfg.modules.put(m.getId(), md);
        }

        for (HudElement el : hud.getElements()) {
            ClientConfig.HudData hd = new ClientConfig.HudData();
            hd.xPercent = el.xPercent;
            hd.yPercent = el.yPercent;
            hd.scale = el.scale;
            hd.opacity = el.opacity;
            hd.visible = el.visible;
            cfg.hud.put(el.id, hd);
        }

        File target = getProfileFile(activeProfile);
        File temp = new File(profilesDir, activeProfile + ".json.tmp");
        Writer writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8);
            GSON.toJson(cfg, writer);
            writer.flush();
            writer.close();
            writer = null;
            try {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            KomaClient.LOGGER.error("Failed to save KOMA config", ex);
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException ignored) {}
            }
        }
    }
}
