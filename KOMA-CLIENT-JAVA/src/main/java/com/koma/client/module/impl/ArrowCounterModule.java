package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Counts remaining arrows across the player's inventory.
 */
public class ArrowCounterModule extends Module {
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public ArrowCounterModule() {
        super("arrow_counter", "Arrow Counter", ModuleCategory.HUD, "Displays total arrows in your inventory.", false, 0);
    }

    public int count() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return 0;
        int total = 0;
        for (ItemStack s : mc.thePlayer.inventory.mainInventory) {
            if (s != null && s.getItem() == Items.arrow) total += s.stackSize;
        }
        return total;
    }

    public String getDisplayText() {
        return "ARROWS: " + count();
    }
}
