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
 * Press the assigned keybind to toggle sprint without holding the sprint key down.
 * Uses vanilla KeyBinding state only (legitimate client behavior).
 */
public class ToggleSprintModule extends Module {
    public final ModuleSetting showHudLabel = addSetting(ModuleSetting.bool("hud", "Show Status HUD", true));
    public final ModuleSetting resumeInGui = addSetting(ModuleSetting.bool("resume", "Resume After GUI", true));

    private boolean sprintToggled = true;

    public ToggleSprintModule() {
        super("toggle_sprint", "ToggleSprint", ModuleCategory.COMBAT, "Toggles continuous sprint via keybind.", true, Keyboard.KEY_R);
    }

    public boolean isSprintToggled() {
        return isEnabled() && sprintToggled;
    }

    public void flipState() {
        sprintToggled = !sprintToggled;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        int code = mc.gameSettings.keyBindSprint.getKeyCode();
        if (mc.currentScreen == null) {
            KeyBinding.setKeyBindState(code, sprintToggled);
        } else if (!resumeInGui.getBoolean()) {
            KeyBinding.setKeyBindState(code, false);
        }
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
        }
    }

    public String getStatusText() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.thePlayer.isSneaking()) {
            return "[Sneaking]";
        }
        return sprintToggled ? "[Sprinting (Toggled)]" : "[Walking]";
    }
}
