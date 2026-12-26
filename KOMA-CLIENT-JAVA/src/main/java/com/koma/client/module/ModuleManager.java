package com.koma.client.module;

import com.koma.client.module.impl.ArmorHUDModule;
import com.koma.client.module.impl.ArrowCounterModule;
import com.koma.client.module.impl.AutoGGModule;
import com.koma.client.module.impl.AutoTextModule;
import com.koma.client.module.impl.BlockOverlayModule;
import com.koma.client.module.impl.BossBarModule;
import com.koma.client.module.impl.CPSCounterModule;
import com.koma.client.module.impl.CPSGraphModule;
import com.koma.client.module.impl.ClearWaterModule;
import com.koma.client.module.impl.ClockModule;
import com.koma.client.module.impl.ComboCounterModule;
import com.koma.client.module.impl.CoordinatesHUDModule;
import com.koma.client.module.impl.CustomChatModule;
import com.koma.client.module.impl.CustomCrosshairModule;
import com.koma.client.module.impl.DamageIndicatorsModule;
import com.koma.client.module.impl.DirectionHUDModule;
import com.koma.client.module.impl.FPSCounterModule;
import com.koma.client.module.impl.FogColorModule;
import com.koma.client.module.impl.FullbrightModule;
import com.koma.client.module.impl.GoldenAppleCounterModule;
import com.koma.client.module.impl.HurtCamModule;
import com.koma.client.module.impl.KeystrokesModule;
import com.koma.client.module.impl.LowFireModule;
import com.koma.client.module.impl.MemoryHUDModule;
import com.koma.client.module.impl.NoBobModule;
import com.koma.client.module.impl.NotificationsModule;
import com.koma.client.module.impl.PackDisplayModule;
import com.koma.client.module.impl.PerformanceModule;
import com.koma.client.module.impl.PingDisplayModule;
import com.koma.client.module.impl.PotionCounterModule;
import com.koma.client.module.impl.PotionHUDModule;
import com.koma.client.module.impl.ReachDisplayModule;
import com.koma.client.module.impl.SaturationHUDModule;
import com.koma.client.module.impl.ScoreboardModule;
import com.koma.client.module.impl.ServerIPModule;
import com.koma.client.module.impl.SessionTimerModule;
import com.koma.client.module.impl.SpeedHUDModule;
import com.koma.client.module.impl.TargetHUDModule;
import com.koma.client.module.impl.TimeChangerModule;
import com.koma.client.module.impl.ToggleSneakModule;
import com.koma.client.module.impl.ToggleSprintModule;
import com.koma.client.module.impl.WaypointsModule;
import com.koma.client.module.impl.ZoomModule;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registry owning all 43 real implemented KOMA CLIENT 4.0 (Minecraft 1.8.9) modules.
 */
public class ModuleManager {
    private final List<Module> modules = new ArrayList<Module>(48);

    public ModuleManager() {
        // Combat (8)
        modules.add(new CPSCounterModule());
        modules.add(new CPSGraphModule());
        modules.add(new ComboCounterModule());
        modules.add(new ReachDisplayModule());
        modules.add(new TargetHUDModule());
        modules.add(new DamageIndicatorsModule());
        modules.add(new ToggleSprintModule());
        modules.add(new ToggleSneakModule());

        // Visuals (10)
        modules.add(new CustomCrosshairModule());
        modules.add(new ZoomModule());
        modules.add(new FullbrightModule());
        modules.add(new TimeChangerModule());
        modules.add(new NoBobModule());
        modules.add(new BlockOverlayModule());
        modules.add(new LowFireModule());
        modules.add(new HurtCamModule());
        modules.add(new ClearWaterModule());
        modules.add(new FogColorModule());

        // HUD (18)
        modules.add(new FPSCounterModule());
        modules.add(new PingDisplayModule());
        modules.add(new KeystrokesModule());
        modules.add(new ArmorHUDModule());
        modules.add(new PotionHUDModule());
        modules.add(new CoordinatesHUDModule());
        modules.add(new DirectionHUDModule());
        modules.add(new ServerIPModule());
        modules.add(new ClockModule());
        modules.add(new MemoryHUDModule());
        modules.add(new WaypointsModule());
        modules.add(new ArrowCounterModule());
        modules.add(new GoldenAppleCounterModule());
        modules.add(new PotionCounterModule());
        modules.add(new SpeedHUDModule());
        modules.add(new SaturationHUDModule());
        modules.add(new PackDisplayModule());
        modules.add(new SessionTimerModule());

        // Interface (6)
        modules.add(new CustomChatModule());
        modules.add(new ScoreboardModule());
        modules.add(new BossBarModule());
        modules.add(new NotificationsModule());
        modules.add(new AutoGGModule());
        modules.add(new AutoTextModule());

        // Performance (1)
        modules.add(new PerformanceModule());
    }

    public void registerEvents() {
        for (Module m : modules) {
            MinecraftForge.EVENT_BUS.register(m);
        }
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getByCategory(ModuleCategory category) {
        List<Module> result = new ArrayList<Module>();
        for (Module m : modules) {
            if (m.getCategory() == category) result.add(m);
        }
        return result;
    }

    public Module getById(String id) {
        for (Module m : modules) {
            if (m.getId().equalsIgnoreCase(id)) return m;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> type) {
        for (Module m : modules) {
            if (type.isInstance(m)) return (T) m;
        }
        return null;
    }
}
