package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Tints the Minecraft horizon and fog color to clean custom atmospheres.
 */
public class FogColorModule extends Module {
    public final ModuleSetting color = addSetting(ModuleSetting.color("color", "Fog Tint", 0,
            0xFF93C5FD, 0xFFE2E8F0, 0xFFFDBA74, 0xFF6EE7B7, 0xFF0F172A));
    public final ModuleSetting blend = addSetting(ModuleSetting.number("blend", "Strength", 0.65f, 0.1f, 1.0f, 0.05f, ""));

    public FogColorModule() {
        super("fog_color", "Fog Tint", ModuleCategory.VISUALS, "Customizes horizon sky fog tint color.", false, 0);
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (!isEnabled()) return;
        int c = color.getColor();
        float r = ((c >> 16) & 0xFF) / 255.0F;
        float g = ((c >> 8) & 0xFF) / 255.0F;
        float b = (c & 0xFF) / 255.0F;
        float k = blend.getNumber();
        event.red = event.red * (1.0f - k) + r * k;
        event.green = event.green * (1.0f - k) + g * k;
        event.blue = event.blue * (1.0f - k) + b * k;
    }
}
