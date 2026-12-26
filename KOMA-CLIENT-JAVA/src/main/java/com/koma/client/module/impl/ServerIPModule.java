package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public class ServerIPModule extends Module {
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public ServerIPModule() {
        super("server_ip", "Server IP", ModuleCategory.HUD, "Displays current multiplayer server address.", false, 0);
    }

    public String getDisplayText() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isSingleplayer()) return "Singleplayer";
        ServerData data = mc.getCurrentServerData();
        return (data != null && data.serverIP != null) ? data.serverIP : "Multiplayer";
    }
}
