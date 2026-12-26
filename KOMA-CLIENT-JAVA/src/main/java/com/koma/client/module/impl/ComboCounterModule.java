package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Counts consecutive melee hits landed before taking damage or timing out.
 */
public class ComboCounterModule extends Module {
    public final ModuleSetting timeoutSec = addSetting(ModuleSetting.number("timeout", "Reset Delay", 4.0f, 1.0f, 10.0f, 0.5f, "s"));
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    private int combo = 0;
    private long lastHitMs = 0L;

    public ComboCounterModule() {
        super("combo_counter", "Combo Counter", ModuleCategory.COMBAT, "Counts consecutive melee hits landed.", true, 0);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && event.entityPlayer == mc.thePlayer && event.target != null) {
            combo++;
            lastHitMs = System.currentTimeMillis();
        }
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && event.entityLiving == mc.thePlayer && event.ammount > 0.0f) {
            combo = 0;
        }
    }

    public int getCurrentCombo() {
        if (combo > 0 && (System.currentTimeMillis() - lastHitMs) > (long) (timeoutSec.getNumber() * 1000.0f)) {
            combo = 0;
        }
        return combo;
    }

    public String getDisplayText() {
        return getCurrentCombo() + " Combo";
    }
}
