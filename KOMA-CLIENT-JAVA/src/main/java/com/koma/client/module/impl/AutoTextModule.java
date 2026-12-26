package com.koma.client.module.impl;

import com.koma.client.KomaClient;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

/**
 * Sends a quick preset chat macro message when its bound key is pressed.
 */
public class AutoTextModule extends Module {
    public final ModuleSetting message = addSetting(ModuleSetting.mode("msg", "Quick Text", 0, "/hub", "glhf!", "gg!", "/lobby"));
    private long lastSentMs = 0L;

    public AutoTextModule() {
        super("auto_text", "Quick Chat Macro", ModuleCategory.INTERFACE,
                "Press keybind (default F6) to send a quick preset command or message.", false, Keyboard.KEY_F6);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!isEnabled() || !Keyboard.getEventKeyState()) return;
        if (getKeyCode() == 0 || Keyboard.getEventKey() != getKeyCode()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || mc.thePlayer == null) return;
        long now = System.currentTimeMillis();
        if (now - lastSentMs < 1500L) return;
        lastSentMs = now;
        String text = message.getMode();
        mc.thePlayer.sendChatMessage(text);
        KomaClient.INSTANCE.notifications.push("Quick Text", text, ColorUtil.ACCENT_VIOLET);
    }
}
