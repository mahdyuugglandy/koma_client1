package com.koma.client.module.impl;

import com.koma.client.KomaClient;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Enables animated slide-in toast notifications when toggling modules, themes, or languages.
 */
public class NotificationsModule extends Module {
    public final ModuleSetting showToggles = addSetting(ModuleSetting.bool("toggles", "Show Toggles", true));

    public NotificationsModule() {
        super("notifications", "Notifications", ModuleCategory.INTERFACE,
                "Animated toast alerts for module toggles, themes, and profiles.", true, 0);
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (!isEnabled() || event.type != RenderGameOverlayEvent.ElementType.TEXT) return;
        KomaClient.INSTANCE.notifications.render(event.resolution);
    }
}
