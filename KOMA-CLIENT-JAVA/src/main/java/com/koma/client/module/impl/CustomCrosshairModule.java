package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Cancels the vanilla crosshair pass and draws a sharp customizable PvP reticle.
 */
public class CustomCrosshairModule extends Module {
    public final ModuleSetting shape = addSetting(ModuleSetting.mode("shape", "Shape", 0, "Cross", "Dot", "T-Shape", "Circle"));
    public final ModuleSetting size = addSetting(ModuleSetting.number("size", "Arm Size", 5, 2, 14, 1, "px"));
    public final ModuleSetting gap = addSetting(ModuleSetting.number("gap", "Center Gap", 2, 0, 10, 1, "px"));
    public final ModuleSetting thickness = addSetting(ModuleSetting.number("thick", "Thickness", 1.0f, 1.0f, 3.0f, 0.5f, "px"));
    public final ModuleSetting centerDot = addSetting(ModuleSetting.bool("dot", "Center Dot", false));
    public final ModuleSetting outline = addSetting(ModuleSetting.bool("outline", "Dark Outline", true));
    public final ModuleSetting color = addSetting(ModuleSetting.color("color", "Color", 0,
            ColorUtil.ACCENT_SOFT, 0xFFFFFFFF, 0xFF4ADE80, 0xFF38BDF8, 0xFFF43F5E));

    public CustomCrosshairModule() {
        super("custom_crosshair", "Custom Crosshair", ModuleCategory.VISUALS, "Draws a customizable PvP crosshair.", true, 0);
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        if (!isEnabled() || event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        event.setCanceled(true);

        ScaledResolution sr = event.resolution;
        float cx = sr.getScaledWidth() / 2.0f;
        float cy = sr.getScaledHeight() / 2.0f;
        int col = color.getColor();
        int outCol = 0xCC000000;
        String mode = shape.getMode();
        float arm = size.getNumber();
        float g = gap.getNumber();
        float t = thickness.getNumber();
        float ht = t / 2.0f;

        if ("Circle".equals(mode)) {
            if (outline.getBoolean()) {
                RenderUtil.drawCircleOutline(cx, cy, g + arm * 0.5f, t + 1.5f, outCol);
            }
            RenderUtil.drawCircleOutline(cx, cy, g + arm * 0.5f, t, col);
        } else if (!"Dot".equals(mode)) {
            // Left arm
            drawArm(cx - g - arm, cy - ht, cx - g, cy + ht, col, outCol);
            // Right arm
            drawArm(cx + g, cy - ht, cx + g + arm, cy + ht, col, outCol);
            // Bottom arm
            drawArm(cx - ht, cy + g, cx + ht, cy + g + arm, col, outCol);
            // Top arm (omitted for T-Shape)
            if (!"T-Shape".equals(mode)) {
                drawArm(cx - ht, cy - g - arm, cx + ht, cy - g, col, outCol);
            }
        }

        if ("Dot".equals(mode) || centerDot.getBoolean()) {
            drawArm(cx - ht, cy - ht, cx + ht, cy + ht, col, outCol);
        }
    }

    private void drawArm(float l, float t, float r, float b, int col, int outCol) {
        if (outline.getBoolean()) {
            RenderUtil.drawFloatRect(l - 0.8f, t - 0.8f, r + 0.8f, b + 0.8f, outCol);
        }
        RenderUtil.drawFloatRect(l, t, r, b, col);
    }
}
