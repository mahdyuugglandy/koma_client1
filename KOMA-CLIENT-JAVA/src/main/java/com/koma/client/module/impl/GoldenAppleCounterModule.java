package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Counts Golden Apples in inventory for UHC, Bedwars, and SkyWars PvP.
 */
public class GoldenAppleCounterModule extends Module {
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public GoldenAppleCounterModule() {
        super("gapple_counter", "Gapple Counter", ModuleCategory.HUD, "Counts Golden Apples in your inventory.", false, 0);
    }

    public int count() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return 0;
        int total = 0;
        for (ItemStack s : mc.thePlayer.inventory.mainInventory) {
            if (s != null && s.getItem() == Items.golden_apple) total += s.stackSize;
        }
        return total;
    }

    public String getDisplayText() {
        return "GAPPLES: " + count();
    }
}
