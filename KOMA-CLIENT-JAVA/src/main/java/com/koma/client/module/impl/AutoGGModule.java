package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Automatically sends a friendly "gg" once after a minigame ends (with cooldown).
 */
public class AutoGGModule extends Module {
    public final ModuleSetting message = addSetting(ModuleSetting.mode("msg", "Message", 0, "gg", "GG!", "gg wp"));
    public final ModuleSetting cooldownSec = addSetting(ModuleSetting.number("cd", "Cooldown", 10, 5, 30, 1, "s"));

    private long lastSentMs = 0L;

    private static final String[] TRIGGERS = new String[] {
        "1st Killer -",
        "1st Place -",
        "Winner:",
        "VICTORY!",
        "GAME OVER!",
        "Winners -"
    };

    public AutoGGModule() {
        super("auto_gg", "AutoGG", ModuleCategory.INTERFACE, "Sends gg automatically after matches.", false, 0);
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (!isEnabled() || event.type == 2 || event.message == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        long now = System.currentTimeMillis();
        if ((now - lastSentMs) < (long) (cooldownSec.getInt() * 1000L)) return;

        String raw = event.message.getUnformattedText();
        if (raw == null || raw.isEmpty()) return;

        for (String trigger : TRIGGERS) {
            if (raw.contains(trigger)) {
                mc.thePlayer.sendChatMessage(message.getMode());
                lastSentMs = now;
                return;
            }
        }
    }
}
