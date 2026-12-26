package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ResourcePackRepository;

import java.util.List;

/**
 * Displays the currently active resource pack name in a sleek HUD badge.
 */
public class PackDisplayModule extends Module {
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public PackDisplayModule() {
        super("pack_display", "Pack Display", ModuleCategory.HUD, "Shows active resource pack name.", false, 0);
    }

    public String getDisplayText() {
        List<ResourcePackRepository.Entry> entries = Minecraft.getMinecraft().getResourcePackRepository().getRepositoryEntries();
        if (entries.isEmpty()) return "Default Pack";
        String name = entries.get(entries.size() - 1).getResourcePackName();
        return name.length() > 18 ? (name.substring(0, 17) + "..") : name;
    }
}
