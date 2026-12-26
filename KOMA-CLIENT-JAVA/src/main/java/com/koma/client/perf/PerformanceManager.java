package com.koma.client.perf;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

/**
 * Stability-first Minecraft 1.8.9 performance configuration and monitoring system.
 * Uses a fixed primitive float[] ring buffer to track frame times with zero heap allocation per frame.
 */
public class PerformanceManager {
    private static final int SAMPLE_CAPACITY = 240;
    private final float[] frameTimesMs = new float[SAMPLE_CAPACITY];
    private int writeIndex = 0;
    private long lastFrameNanos = 0L;
    private String cachedGpuRenderer = null;

    public PerformancePreset preset = PerformancePreset.MEDIUM;
    public int renderDistance = 10;
    public int maxFps = 260;
    public int particleSetting = 1; // 0 = All, 1 = Decreased, 2 = Minimal
    public int ambientOcclusion = 1; // 0 = Off, 1 = Min, 2 = Max
    public boolean useVbos = true;
    public boolean fastGraphics = true;
    public boolean entityShadows = false;
    public int cloudsMode = 0; // 0 = Off, 1 = Fast, 2 = Fancy
    public int mipmapLevels = 2;
    public boolean guiAnimations = true;
    public boolean showPerfOverlay = false;

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        long now = System.nanoTime();
        if (lastFrameNanos != 0L) {
            float dtMs = (now - lastFrameNanos) / 1000000.0f;
            if (dtMs > 0.0f && dtMs < 500.0f) {
                frameTimesMs[writeIndex] = dtMs;
                writeIndex = (writeIndex + 1) % SAMPLE_CAPACITY;
            }
        }
        lastFrameNanos = now;
    }

    public float getAverageFrameTimeMs() {
        float sum = 0.0f;
        int valid = 0;
        for (int i = 0; i < SAMPLE_CAPACITY; i++) {
            float v = frameTimesMs[i];
            if (v > 0.0f) {
                sum += v;
                valid++;
            }
        }
        return valid == 0 ? 0.0f : (sum / valid);
    }

    public float getWorstFrameTimeMs() {
        float max = 0.0f;
        for (int i = 0; i < SAMPLE_CAPACITY; i++) {
            if (frameTimesMs[i] > max) {
                max = frameTimesMs[i];
            }
        }
        return max;
    }

    public long getUsedMemoryMb() {
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
    }

    public long getMaxMemoryMb() {
        return Runtime.getRuntime().maxMemory() / (1024L * 1024L);
    }

    public String getGpuRenderer() {
        if (cachedGpuRenderer == null) {
            try {
                String gl = GL11.glGetString(GL11.GL_RENDERER);
                cachedGpuRenderer = (gl != null && gl.length() > 0) ? gl : "Unknown OpenGL";
            } catch (Exception ignored) {
                cachedGpuRenderer = "Unavailable";
            }
        }
        return cachedGpuRenderer;
    }

    public void applyPreset(PerformancePreset next) {
        this.preset = next;
        if (next == PerformancePreset.LOW) {
            renderDistance = 6;
            maxFps = 260;
            particleSetting = 2;
            ambientOcclusion = 0;
            useVbos = true;
            fastGraphics = true;
            entityShadows = false;
            cloudsMode = 0;
            mipmapLevels = 0;
            guiAnimations = false;
        } else if (next == PerformancePreset.MEDIUM) {
            renderDistance = 10;
            maxFps = 260;
            particleSetting = 1;
            ambientOcclusion = 1;
            useVbos = true;
            fastGraphics = true;
            entityShadows = false;
            cloudsMode = 0;
            mipmapLevels = 2;
            guiAnimations = true;
        } else if (next == PerformancePreset.HIGH) {
            renderDistance = 14;
            maxFps = 260;
            particleSetting = 0;
            ambientOcclusion = 2;
            useVbos = true;
            fastGraphics = false;
            entityShadows = true;
            cloudsMode = 1;
            mipmapLevels = 4;
            guiAnimations = true;
        }
        applyToGameSettings(Minecraft.getMinecraft().gameSettings);
    }

    public void cyclePreset() {
        if (preset == PerformancePreset.LOW) {
            applyPreset(PerformancePreset.MEDIUM);
        } else if (preset == PerformancePreset.MEDIUM) {
            applyPreset(PerformancePreset.HIGH);
        } else {
            applyPreset(PerformancePreset.LOW);
        }
    }

    public void applyToGameSettings(GameSettings gs) {
        if (gs == null) return;
        gs.renderDistanceChunks = clamp(renderDistance, 2, 32);
        gs.limitFramerate = clamp(maxFps, 10, 260);
        gs.particleSetting = clamp(particleSetting, 0, 2);
        gs.ambientOcclusion = clamp(ambientOcclusion, 0, 2);
        gs.useVbo = useVbos;
        gs.fancyGraphics = !fastGraphics;
        gs.entityShadows = entityShadows;
        gs.clouds = clamp(cloudsMode, 0, 2);
        gs.mipmapLevels = clamp(mipmapLevels, 0, 4);
        gs.saveOptions();
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
