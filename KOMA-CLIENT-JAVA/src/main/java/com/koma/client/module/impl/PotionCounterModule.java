package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;

/**
 * Counts splash healing / combat potions left in inventory.
 */
public class PotionCounterModule extends Module {
    public final ModuleSetting splashOnly = addSetting(ModuleSetting.bool("splash", "Splash Only", true));
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    public PotionCounterModule() {
        super("potion_counter", "Pot Counter", ModuleCategory.HUD, "Counts potions left in your inventory.", false, 0);
    }

    public int count() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return 0;
        int total = 0;
        for (ItemStack s : mc.thePlayer.inventory.mainInventory) {
            if (s != null && s.getItem() == Items.potionitem) {
                if (!splashOnly.getBoolean() || ItemPotion.isSplash(s.getMetadata())) {
                    total += s.stackSize;
                }
            }
        }
        return total;
    }

    public String getDisplayText() {
        return "POTS: " + count();
    }
}
