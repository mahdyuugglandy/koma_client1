package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

/**
 * Smooth FOV camera zoom using Forge 1.8.9's EntityViewRenderEvent.FOVModifier.
 * Supports sensitivity damping and optional cinematic smoothing.
 */
public class ZoomModule extends Module {
    public final ModuleSetting targetFov = addSetting(ModuleSetting.number("fov", "Target FOV", 22, 10, 45, 1, "°"));
    public final ModuleSetting smooth = addSetting(ModuleSetting.bool("smooth", "Smooth Zoom", true));
    public final ModuleSetting dampSensitivity = addSetting(ModuleSetting.bool("sens", "Scale Sensitivity", true));
    public final ModuleSetting cinematic = addSetting(ModuleSetting.bool("cinematic", "Cinematic Camera", false));

    private float zoomFactor = 1.0f;
    private Float savedSensitivity = null;
    private Boolean savedSmoothCamera = null;
    private long lastTickNanos = 0L;

    public ZoomModule() {
        super("zoom", "Zoom", ModuleCategory.VISUALS, "Smooth FOV camera zoom while holding key.", true, Keyboard.KEY_C);
    }

    @SubscribeEvent
    public void onFovModify(EntityViewRenderEvent.FOVModifier event) {
        Minecraft mc = Minecraft.getMinecraft();
        boolean holding = isEnabled()
                && mc.currentScreen == null
                && getKeyCode() > 0
                && getKeyCode() < Keyboard.KEYBOARD_SIZE
                && Keyboard.isKeyDown(getKeyCode());

        float baseFov = Math.max(30.0f, mc.gameSettings.fovSetting);
        float goal = holding ? (targetFov.getNumber() / baseFov) : 1.0f;

        long now = System.nanoTime();
        float dt = lastTickNanos == 0L ? 0.016f : Math.min(0.1f, (now - lastTickNanos) / 1000000000.0f);
        lastTickNanos = now;

        if (smooth.getBoolean()) {
            float lerp = Math.min(1.0f, dt * 14.0f);
            zoomFactor += (goal - zoomFactor) * lerp;
        } else {
            zoomFactor = goal;
        }

        if (holding) {
            if (dampSensitivity.getBoolean() && savedSensitivity == null) {
                savedSensitivity = mc.gameSettings.mouseSensitivity;
                mc.gameSettings.mouseSensitivity = savedSensitivity * 0.45f;
            }
            if (cinematic.getBoolean() && savedSmoothCamera == null) {
                savedSmoothCamera = mc.gameSettings.smoothCamera;
                mc.gameSettings.smoothCamera = true;
            }
        } else {
            restoreCameraState(mc);
        }

        if (Math.abs(1.0f - zoomFactor) > 0.002f) {
            event.setFOV(event.getFOV() * zoomFactor);
        }
    }

    @Override
    protected void onDisable() {
        restoreCameraState(Minecraft.getMinecraft());
        zoomFactor = 1.0f;
    }

    private void restoreCameraState(Minecraft mc) {
        if (savedSensitivity != null) {
            mc.gameSettings.mouseSensitivity = savedSensitivity;
            savedSensitivity = null;
        }
        if (savedSmoothCamera != null) {
            mc.gameSettings.smoothCamera = savedSmoothCamera;
            savedSmoothCamera = null;
        }
    }
}
