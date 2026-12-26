package com.koma.client.hud;

import com.koma.client.KomaClient;
import com.koma.client.gui.PerformanceOverlay;
import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.ModuleManager;
import com.koma.client.module.impl.ArmorHUDModule;
import com.koma.client.module.impl.ArrowCounterModule;
import com.koma.client.module.impl.CPSCounterModule;
import com.koma.client.module.impl.CPSGraphModule;
import com.koma.client.module.impl.ClockModule;
import com.koma.client.module.impl.ComboCounterModule;
import com.koma.client.module.impl.CoordinatesHUDModule;
import com.koma.client.module.impl.DirectionHUDModule;
import com.koma.client.module.impl.FPSCounterModule;
import com.koma.client.module.impl.GoldenAppleCounterModule;
import com.koma.client.module.impl.KeystrokesModule;
import com.koma.client.module.impl.MemoryHUDModule;
import com.koma.client.module.impl.PackDisplayModule;
import com.koma.client.module.impl.PingDisplayModule;
import com.koma.client.module.impl.PotionCounterModule;
import com.koma.client.module.impl.PotionHUDModule;
import com.koma.client.module.impl.ReachDisplayModule;
import com.koma.client.module.impl.SaturationHUDModule;
import com.koma.client.module.impl.ServerIPModule;
import com.koma.client.module.impl.SessionTimerModule;
import com.koma.client.module.impl.SpeedHUDModule;
import com.koma.client.module.impl.TargetHUDModule;
import com.koma.client.module.impl.ToggleSneakModule;
import com.koma.client.module.impl.ToggleSprintModule;
import com.koma.client.module.impl.WaypointsModule;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Owns and renders all 24 draggable HUD widgets with crisp obsidian glass chrome
 * and supersampled Outfit / DM Sans / JetBrains Mono / Vazirmatn typography.
 */
public class HudManager {
    private final Map<String, HudElement> elements = new LinkedHashMap<String, HudElement>();

    public HudManager() {
        register(new HudElement("fps", "FPS Counter", 2.0f, 3.0f, 64, 16, 1.0f, 0.92f, true));
        register(new HudElement("cps", "CPS Counter", 2.0f, 8.2f, 76, 16, 1.0f, 0.92f, true));
        register(new HudElement("ping", "Ping Display", 2.0f, 13.4f, 64, 16, 1.0f, 0.92f, true));
        register(new HudElement("combo", "Combo Counter", 2.0f, 18.6f, 72, 16, 1.0f, 0.92f, true));
        register(new HudElement("reach", "Reach Display", 2.0f, 23.8f, 82, 16, 1.0f, 0.92f, true));
        register(new HudElement("coords", "Coordinates", 2.0f, 30.0f, 84, 42, 0.95f, 0.90f, true));
        register(new HudElement("keystrokes", "Keystrokes", 2.0f, 46.5f, 76, 86, 0.95f, 0.92f, true));
        register(new HudElement("potions", "Potion HUD", 2.0f, 76.0f, 110, 34, 0.95f, 0.92f, true));
        register(new HudElement("direction", "Direction", 41.0f, 2.5f, 116, 16, 1.0f, 0.92f, true));
        register(new HudElement("armor", "Armor HUD", 88.0f, 64.0f, 52, 74, 0.95f, 0.94f, true));
        register(new HudElement("status", "Sprint / Sneak", 2.0f, 92.5f, 108, 16, 0.95f, 0.90f, true));
        register(new HudElement("cps_graph", "CPS Graph", 82.0f, 4.0f, 88, 28, 1.0f, 0.92f, true));
        register(new HudElement("server_ip", "Server IP", 82.0f, 14.0f, 88, 16, 0.95f, 0.90f, true));
        register(new HudElement("clock", "Clock", 82.0f, 20.0f, 58, 16, 0.95f, 0.90f, true));
        register(new HudElement("memory", "Memory HUD", 82.0f, 26.0f, 74, 16, 0.95f, 0.90f, true));
        register(new HudElement("waypoint", "Waypoint", 41.0f, 8.5f, 106, 16, 0.95f, 0.90f, true));

        // New KOMA 4.0 widgets
        register(new HudElement("target_hud", "Target HUD", 58.0f, 58.0f, 138, 38, 1.0f, 0.95f, true));
        register(new HudElement("arrows", "Arrow Counter", 82.0f, 32.0f, 74, 16, 0.95f, 0.90f, true));
        register(new HudElement("gapples", "Gapple Counter", 82.0f, 38.0f, 78, 16, 0.95f, 0.90f, true));
        register(new HudElement("pots", "Pot Counter", 82.0f, 44.0f, 64, 16, 0.95f, 0.90f, true));
        register(new HudElement("speed", "Speed HUD", 82.0f, 50.0f, 70, 16, 0.95f, 0.90f, true));
        register(new HudElement("saturation", "Saturation", 82.0f, 56.0f, 68, 16, 0.95f, 0.90f, true));
        register(new HudElement("pack", "Pack Display", 41.0f, 14.0f, 92, 16, 0.95f, 0.90f, true));
        register(new HudElement("session", "Session Timer", 82.0f, 62.0f, 62, 16, 0.95f, 0.90f, true));
    }

    private void register(HudElement el) {
        elements.put(el.id, el);
    }

    public HudElement getElement(String id) { return elements.get(id); }
    public Collection<HudElement> getElements() { return elements.values(); }

    public void resetAll() {
        for (HudElement el : elements.values()) el.reset();
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;
        if (mc.currentScreen instanceof HudEditorScreen) return;
        renderAll(event.resolution, false);
    }

    public void renderAll(ScaledResolution sr) {
        renderAll(sr, false);
    }

    public void renderAll(ScaledResolution sr, boolean preview) {
        ModuleManager mm = KomaClient.INSTANCE.moduleManager;
        int sw = sr.getScaledWidth();
        int sh = sr.getScaledHeight();
        KomaFontRenderer mono = KomaFonts.mono();
        KomaFontRenderer body = KomaFonts.body();

        FPSCounterModule fps = mm.getModule(FPSCounterModule.class);
        if (fps != null && fps.isEnabled()) {
            drawBadge(mono, elements.get("fps"), sw, sh, fps.getDisplayText(), fps.textColor.getColor(), fps.drawBackground.getBoolean());
        }

        CPSCounterModule cps = mm.getModule(CPSCounterModule.class);
        int lCps = cps != null ? cps.getLeftCps() : 0;
        int rCps = cps != null ? cps.getRightCps() : 0;
        if (cps != null && cps.isEnabled()) {
            drawBadge(mono, elements.get("cps"), sw, sh, cps.getDisplayText(), ColorUtil.TEXT_PRIMARY, cps.drawBackground.getBoolean());
        }

        PingDisplayModule ping = mm.getModule(PingDisplayModule.class);
        if (ping != null && ping.isEnabled()) {
            int ms = ping.getPingMs();
            drawBadge(mono, elements.get("ping"), sw, sh, ping.getDisplayText(), ping.getDisplayColor(ms), ping.drawBackground.getBoolean());
        }

        ComboCounterModule combo = mm.getModule(ComboCounterModule.class);
        if (combo != null && combo.isEnabled()) {
            drawBadge(mono, elements.get("combo"), sw, sh, combo.getDisplayText(), ColorUtil.ACCENT_SOFT, combo.drawBg.getBoolean());
        }

        ReachDisplayModule reach = mm.getModule(ReachDisplayModule.class);
        if (reach != null && reach.isEnabled()) {
            drawBadge(mono, elements.get("reach"), sw, sh, reach.getDisplayText(), ColorUtil.TEXT_PRIMARY, reach.drawBg.getBoolean());
        }

        ServerIPModule ip = mm.getModule(ServerIPModule.class);
        if (ip != null && ip.isEnabled()) {
            drawBadge(body, elements.get("server_ip"), sw, sh, ip.getDisplayText(), ColorUtil.ACCENT_SOFT, ip.drawBg.getBoolean());
        }

        ClockModule clock = mm.getModule(ClockModule.class);
        if (clock != null && clock.isEnabled()) {
            drawBadge(mono, elements.get("clock"), sw, sh, clock.getDisplayText(), ColorUtil.TEXT_PRIMARY, clock.drawBg.getBoolean());
        }

        MemoryHUDModule mem = mm.getModule(MemoryHUDModule.class);
        if (mem != null && mem.isEnabled()) {
            drawBadge(mono, elements.get("memory"), sw, sh, mem.getDisplayText(), ColorUtil.TEXT_PRIMARY, mem.drawBg.getBoolean());
        }

        WaypointsModule wp = mm.getModule(WaypointsModule.class);
        if (wp != null && wp.isEnabled()) {
            drawBadge(body, elements.get("waypoint"), sw, sh, wp.getDisplayText(), ColorUtil.ACCENT_SOFT, wp.drawBg.getBoolean());
        }

        ArrowCounterModule arrows = mm.getModule(ArrowCounterModule.class);
        if (arrows != null && arrows.isEnabled()) {
            int cnt = arrows.count();
            drawBadge(mono, elements.get("arrows"), sw, sh, arrows.getDisplayText(),
                    cnt <= 4 ? 0xFFF87171 : ColorUtil.TEXT_PRIMARY, arrows.drawBg.getBoolean());
        }

        GoldenAppleCounterModule gapples = mm.getModule(GoldenAppleCounterModule.class);
        if (gapples != null && gapples.isEnabled()) {
            drawBadge(mono, elements.get("gapples"), sw, sh, gapples.getDisplayText(), 0xFFFBBF24, gapples.drawBg.getBoolean());
        }

        PotionCounterModule potCnt = mm.getModule(PotionCounterModule.class);
        if (potCnt != null && potCnt.isEnabled()) {
            drawBadge(mono, elements.get("pots"), sw, sh, potCnt.getDisplayText(), 0xFF34D399, potCnt.drawBg.getBoolean());
        }

        SpeedHUDModule speed = mm.getModule(SpeedHUDModule.class);
        if (speed != null && speed.isEnabled()) {
            drawBadge(mono, elements.get("speed"), sw, sh, speed.getDisplayText(), ColorUtil.ACCENT_SOFT, speed.drawBg.getBoolean());
        }

        SaturationHUDModule sat = mm.getModule(SaturationHUDModule.class);
        if (sat != null && sat.isEnabled()) {
            drawBadge(mono, elements.get("saturation"), sw, sh, sat.getDisplayText(), ColorUtil.TEXT_PRIMARY, sat.drawBg.getBoolean());
        }

        PackDisplayModule pack = mm.getModule(PackDisplayModule.class);
        if (pack != null && pack.isEnabled()) {
            drawBadge(body, elements.get("pack"), sw, sh, pack.getDisplayText(), ColorUtil.TEXT_PRIMARY, pack.drawBg.getBoolean());
        }

        SessionTimerModule session = mm.getModule(SessionTimerModule.class);
        if (session != null && session.isEnabled()) {
            drawBadge(mono, elements.get("session"), sw, sh, session.getDisplayText(), ColorUtil.ACCENT_SOFT, session.drawBg.getBoolean());
        }

        TargetHUDModule tHud = mm.getModule(TargetHUDModule.class);
        HudElement tEl = elements.get("target_hud");
        if (tHud != null && tHud.isEnabled() && tEl != null && tEl.visible) {
            pushHudTransform(tEl, sw, sh);
            tHud.render(0, 0, tEl.opacity, preview);
            GlStateManager.popMatrix();
        }

        CPSGraphModule graph = mm.getModule(CPSGraphModule.class);
        HudElement graphEl = elements.get("cps_graph");
        if (graph != null && graph.isEnabled() && graphEl != null && graphEl.visible) {
            pushHudTransform(graphEl, sw, sh);
            graph.render(0, 0, graphEl.opacity);
            GlStateManager.popMatrix();
        }

        CoordinatesHUDModule coords = mm.getModule(CoordinatesHUDModule.class);
        HudElement coordsEl = elements.get("coords");
        if (coords != null && coords.isEnabled() && coordsEl != null && coordsEl.visible) {
            pushHudTransform(coordsEl, sw, sh);
            coords.render(0, 0, coordsEl.opacity);
            GlStateManager.popMatrix();
        }

        KeystrokesModule ks = mm.getModule(KeystrokesModule.class);
        HudElement ksEl = elements.get("keystrokes");
        if (ks != null && ks.isEnabled() && ksEl != null && ksEl.visible) {
            pushHudTransform(ksEl, sw, sh);
            ks.render(0, 0, ksEl.opacity, lCps, rCps);
            GlStateManager.popMatrix();
        }

        PotionHUDModule pot = mm.getModule(PotionHUDModule.class);
        HudElement potEl = elements.get("potions");
        if (pot != null && pot.isEnabled() && potEl != null && potEl.visible) {
            pushHudTransform(potEl, sw, sh);
            pot.render(0, 0, potEl.opacity);
            GlStateManager.popMatrix();
        }

        DirectionHUDModule dir = mm.getModule(DirectionHUDModule.class);
        HudElement dirEl = elements.get("direction");
        if (dir != null && dir.isEnabled() && dirEl != null && dirEl.visible) {
            pushHudTransform(dirEl, sw, sh);
            dir.render(0, 0, dirEl.opacity);
            GlStateManager.popMatrix();
        }

        ArmorHUDModule armor = mm.getModule(ArmorHUDModule.class);
        HudElement armorEl = elements.get("armor");
        if (armor != null && armor.isEnabled() && armorEl != null && armorEl.visible) {
            pushHudTransform(armorEl, sw, sh);
            armor.render(0, 0, armorEl.opacity);
            GlStateManager.popMatrix();
        }

        ToggleSprintModule ts = mm.getModule(ToggleSprintModule.class);
        ToggleSneakModule tn = mm.getModule(ToggleSneakModule.class);
        HudElement statusEl = elements.get("status");
        if (statusEl != null && statusEl.visible) {
            String statusText = null;
            if (tn != null && tn.isEnabled() && tn.showHudLabel.getBoolean() && tn.isSneakToggled()) {
                statusText = tn.getStatusText();
            } else if (ts != null && ts.isEnabled() && ts.showHudLabel.getBoolean()) {
                statusText = ts.getStatusText();
            }
            if (statusText != null) {
                drawBadge(body, statusEl, sw, sh, statusText, ColorUtil.TEXT_PRIMARY, true);
            }
        }

        if (KomaClient.INSTANCE.performanceManager.showPerfOverlay) {
            PerformanceOverlay.render(sw - 196, 8, 0.94f);
        }
    }

    private void pushHudTransform(HudElement el, int sw, int sh) {
        float px = (el.xPercent / 100.0f) * sw;
        float py = (el.yPercent / 100.0f) * sh;
        GlStateManager.pushMatrix();
        GlStateManager.translate(px, py, 0.0f);
        GlStateManager.scale(el.scale, el.scale, 1.0f);
    }

    private void drawBadge(KomaFontRenderer font, HudElement el, int sw, int sh, String text, int textColor, boolean drawBg) {
        if (el == null || !el.visible) return;
        pushHudTransform(el, sw, sh);
        float tw = font.getStringWidth(text);
        float w = tw + 14.0f;
        float h = 16.0f;
        if (drawBg) {
            RoundedShader.drawRoundedGradientBorder(0, 0, w, h, 5.5f,
                    ColorUtil.withAlpha(0x111827, el.opacity * 0.84f),
                    ColorUtil.withAlpha(0x0B0F18, el.opacity * 0.88f),
                    0.9f, ColorUtil.withAlpha(0xFFFFFF, el.opacity * 0.11f));
        }
        font.drawStringWithShadow(text, 7.0f, (h - font.getHeight()) * 0.5f + 0.5f,
                ColorUtil.withAlpha(textColor, Math.max(0.45f, el.opacity)));
        GlStateManager.popMatrix();
    }
}
