package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

/**
 * Displays equipped armor items and remaining durability cleanly.
 */
public class ArmorHUDModule extends Module {
    public final ModuleSetting orientation = addSetting(ModuleSetting.mode("layout", "Orientation", 0, "Vertical", "Horizontal"));
    public final ModuleSetting durability = addSetting(ModuleSetting.mode("durability", "Durability", 1, "Off", "Numbers", "Percent"));
    public final ModuleSetting showHeld = addSetting(ModuleSetting.bool("held", "Include Held Item", false));

    public ArmorHUDModule() {
        super("armor_hud", "Armor HUD", ModuleCategory.HUD, "Shows equipped armor and durability.", true, 0);
    }

    public void render(int x, int y, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        RenderItem itemRenderer = mc.getRenderItem();
        FontRenderer fr = mc.fontRendererObj;
        boolean vertical = "Vertical".equals(orientation.getMode());
        String durMode = durability.getMode();

        RenderHelper.enableGUIStandardItemLighting();
        int offset = 0;

        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.thePlayer.inventory.armorInventory[i];
            if (stack == null) continue;
            drawEntry(itemRenderer, fr, stack, vertical ? x : x + offset, vertical ? y + offset : y, durMode, alpha);
            offset += vertical ? 18 : 42;
        }

        if (showHeld.getBoolean()) {
            ItemStack held = mc.thePlayer.getHeldItem();
            if (held != null) {
                drawEntry(itemRenderer, fr, held, vertical ? x : x + offset, vertical ? y + offset : y, durMode, alpha);
            }
        }

        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawEntry(RenderItem renderer, FontRenderer fr, ItemStack stack, int x, int y, String durMode, float alpha) {
        renderer.renderItemAndEffectIntoGUI(stack, x, y);
        if (!"Off".equals(durMode) && stack.isItemStackDamageable()) {
            int max = Math.max(1, stack.getMaxDamage());
            int rem = Math.max(0, max - stack.getItemDamage());
            int pct = (rem * 100) / max;
            String text = "Percent".equals(durMode) ? (pct + "%") : Integer.toString(rem);
            int color = pct > 35 ? ColorUtil.TEXT_PRIMARY : (pct > 15 ? ColorUtil.STATUS_WARN : ColorUtil.STATUS_ERROR);
            fr.drawStringWithShadow(text, x + 19, y + 4, ColorUtil.withAlpha(color, Math.max(0.4f, alpha)));
        }
    }
}
