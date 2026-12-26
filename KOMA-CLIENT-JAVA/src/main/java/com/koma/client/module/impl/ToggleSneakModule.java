package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/**
 * Safe client-side ToggleSneak that automatically releases crouch inside GUIs.
 */
public class ToggleSneakModule extends Module {
    public final ModuleSetting releaseInGui = addSetting(ModuleSetting.bool("release_gui", "Release in GUIs", true));
    public final ModuleSetting showHudLabel = addSetting(ModuleSetting.bool("hud", "Show Status HUD", true));

    private boolean sneakToggled = false;

    public ToggleSneakModule() {
        super("toggle_sneak", "ToggleSneak", ModuleCategory.COMBAT, "Safe sneak toggle (releases in menus).", false, Keyboard.KEY_V);
    }

    public boolean isSneakToggled() {
        return isEnabled() && sneakToggled;
    }

    public void flipState() {
        sneakToggled = !sneakToggled;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        boolean shouldSneak = sneakToggled && (!releaseInGui.getBoolean() || mc.currentScreen == null);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), shouldSneak);
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
        }
    }

    public String getStatusText() {
        return sneakToggled ? "[Sneaking (Toggled)]" : "[Standing]";
    }
}
