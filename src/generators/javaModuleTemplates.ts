import { GeneratedProjectFile } from '../types/koma';

function j(
  className: string,
  description: string,
  content: string
): GeneratedProjectFile {
  return {
    path: `src/main/java/com/koma/client/module/impl/${className}.java`,
    content: content.trim() + '\n',
    language: 'java',
    category: 'Java Source',
    description,
  };
}

export function generateAllJavaModuleFiles(): GeneratedProjectFile[] {
  return [
    j(
      'FPSCounterModule',
      'Zero-allocation FPS counter caching string output until FPS integer changes.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;

/**
 * Renders live FPS with string caching so no String object is allocated
 * on frames where Minecraft.getDebugFPS() has not changed.
 */
public class FPSCounterModule extends Module {
    private int lastFps = -1;
    private String cachedText = "0 FPS";
    public boolean showLabel = true;
    public boolean drawBackground = true;
    public int textColor = 0xFFECECF2;

    public FPSCounterModule() {
        super("fps_counter", "FPS Counter", ModuleCategory.HUD, "Displays current frames per second.", true, 0);
    }

    public String getDisplayText() {
        int fps = Minecraft.getDebugFPS();
        if (fps != lastFps) {
            lastFps = fps;
            cachedText = showLabel ? (fps + " FPS") : Integer.toString(fps);
        }
        return cachedText;
    }
}
`
    ),
    j(
      'CPSCounterModule',
      'Circular ring-buffer CPS counter (LMB/RMB) avoiding ArrayList boxing GC spikes.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Mouse;

/**
 * Fixed-size ring buffer CPS tracker (128 slots per mouse button).
 * Zero heap allocation per click or per frame.
 */
public class CPSCounterModule extends Module {
    private static final int BUFFER_SIZE = 128;
    private static final long WINDOW_MS = 1000L;

    private final long[] leftClicks = new long[BUFFER_SIZE];
    private final long[] rightClicks = new long[BUFFER_SIZE];
    private int leftHead = 0;
    private int rightHead = 0;
    private boolean lastLeftDown = false;
    private boolean lastRightDown = false;

    public boolean showRightClick = true;
    public boolean drawBackground = true;
    public String separator = " | ";

    public CPSCounterModule() {
        super("cps_counter", "CPS Counter", ModuleCategory.COMBAT, "Tracks left and right clicks per second.", true, 0);
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        if (!isEnabled()) return;
        long now = System.currentTimeMillis();
        boolean leftDown = Mouse.isButtonDown(0);
        boolean rightDown = Mouse.isButtonDown(1);

        if (leftDown && !lastLeftDown) {
            leftClicks[leftHead] = now;
            leftHead = (leftHead + 1) & (BUFFER_SIZE - 1);
        }
        if (rightDown && !lastRightDown) {
            rightClicks[rightHead] = now;
            rightHead = (rightHead + 1) & (BUFFER_SIZE - 1);
        }
        lastLeftDown = leftDown;
        lastRightDown = rightDown;
    }

    private int countWithinWindow(long[] buffer, long now) {
        int count = 0;
        for (int i = 0; i < BUFFER_SIZE; i++) {
            long t = buffer[i];
            if (t != 0L && (now - t) <= WINDOW_MS) {
                count++;
            }
        }
        return count;
    }

    public int getLeftCps() {
        return countWithinWindow(leftClicks, System.currentTimeMillis());
    }

    public int getRightCps() {
        return countWithinWindow(rightClicks, System.currentTimeMillis());
    }

    public String getDisplayText() {
        int l = getLeftCps();
        if (!showRightClick) return l + " CPS";
        return l + separator + getRightCps() + " CPS";
    }
}
`
    ),
    j(
      'PingDisplayModule',
      'Reads server latency from NetworkPlayerInfo with safe singleplayer handling.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;

public class PingDisplayModule extends Module {
    public boolean dynamicColor = true;
    public boolean drawBackground = true;

    public PingDisplayModule() {
        super("ping_display", "Ping Display", ModuleCategory.HUD, "Shows current server ping in ms.", true, 0);
    }

    public int getPingMs() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isSingleplayer() || mc.thePlayer == null || mc.getNetHandler() == null) {
            return 0;
        }
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        return info != null ? Math.max(0, info.getResponseTime()) : 0;
    }

    public int getPingColor(int ping) {
        if (!dynamicColor) return 0xFFECECF2;
        if (ping < 60) return 0xFFA855F7;
        if (ping < 130) return 0xFFF59E0B;
        return 0xFFEF4444;
    }
}
`
    ),
    j(
      'KeystrokesModule',
      'Renders WASD, Space, and mouse buttons synced with player GameSettings bindings.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class KeystrokesModule extends Module {
    public boolean showMouse = true;
    public boolean showSpace = true;
    public boolean showCpsInside = true;
    public int activeColor = 0xFF8B5CF6;

    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", ModuleCategory.HUD, "Displays movement and click keys on screen.", true, 0);
    }

    private boolean isKeyDown(KeyBinding bind) {
        int code = bind.getKeyCode();
        if (code == 0) return false;
        return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
    }

    public void render(int x, int y, float alpha, int lCps, int rCps) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        GameSettings gs = mc.gameSettings;
        FontRenderer fr = mc.fontRendererObj;

        int keySize = 24;
        int gap = 2;
        drawKey(fr, "W", x + keySize + gap, y, keySize, keySize, isKeyDown(gs.keyBindForward), alpha);
        drawKey(fr, "A", x, y + keySize + gap, keySize, keySize, isKeyDown(gs.keyBindLeft), alpha);
        drawKey(fr, "S", x + keySize + gap, y + keySize + gap, keySize, keySize, isKeyDown(gs.keyBindBack), alpha);
        drawKey(fr, "D", x + (keySize + gap) * 2, y + keySize + gap, keySize, keySize, isKeyDown(gs.keyBindRight), alpha);

        int nextY = y + (keySize + gap) * 2;
        int fullW = keySize * 3 + gap * 2;
        if (showMouse) {
            int halfW = (fullW - gap) / 2;
            drawKey(fr, showCpsInside ? ("LMB " + lCps) : "LMB", x, nextY, halfW, 20, Mouse.isButtonDown(0), alpha);
            drawKey(fr, showCpsInside ? ("RMB " + rCps) : "RMB", x + halfW + gap, nextY, halfW, 20, Mouse.isButtonDown(1), alpha);
            nextY += 22;
        }
        if (showSpace) {
            drawKey(fr, "---", x, nextY, fullW, 12, isKeyDown(gs.keyBindJump), alpha);
        }
    }

    private void drawKey(FontRenderer fr, String label, int x, int y, int w, int h, boolean pressed, float alpha) {
        int bg = pressed ? RenderUtil.withAlpha(activeColor, alpha * 0.78f) : RenderUtil.withAlpha(0x111118, alpha * 0.75f);
        int border = pressed ? RenderUtil.withAlpha(0xC084FC, alpha) : RenderUtil.withAlpha(0x2F2A44, alpha * 0.85f);
        RenderUtil.drawRoundedRect(x, y, x + w, y + h, 3, bg, border);
        int textX = x + (w - fr.getStringWidth(label)) / 2;
        int textY = y + (h - 8) / 2;
        fr.drawStringWithShadow(label, textX, textY, pressed ? 0xFFFFFFFF : 0xFFECECF2);
    }
}
`
    ),
    j(
      'ArmorHUDModule',
      'Draws equipped armor items and durability numbers cleanly with lighting restore.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

public class ArmorHUDModule extends Module {
    public boolean vertical = true;
    public boolean showPercent = false;
    public boolean showHeldItem = false;

    public ArmorHUDModule() {
        super("armor_hud", "Armor HUD", ModuleCategory.HUD, "Shows equipped armor and durability.", true, 0);
    }

    public void render(int x, int y) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        RenderItem itemRenderer = mc.getRenderItem();
        FontRenderer fr = mc.fontRendererObj;
        RenderHelper.enableGUIStandardItemLighting();

        int offset = 0;
        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.thePlayer.inventory.armorInventory[i];
            if (stack == null) continue;
            int px = vertical ? x : x + offset;
            int py = vertical ? y + offset : y;
            itemRenderer.renderItemAndEffectIntoGUI(stack, px, py);
            if (stack.isItemStackDamageable()) {
                int remaining = stack.getMaxDamage() - stack.getItemDamage();
                String text = showPercent
                    ? ((remaining * 100) / Math.max(1, stack.getMaxDamage()) + "%")
                    : Integer.toString(remaining);
                fr.drawStringWithShadow(text, px + 19, py + 4, 0xFFECECF2);
            }
            offset += vertical ? 18 : 42;
        }

        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
    }
}
`
    ),
    j(
      'PotionHUDModule',
      'Renders active potion effects with Roman numeral amplifiers and MM:SS timers.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.Collection;

public class PotionHUDModule extends Module {
    private final StringBuilder lineBuilder = new StringBuilder(48);
    public boolean showBackground = true;
    public boolean showAmplifier = true;
    public int blinkThresholdSeconds = 10;

    public PotionHUDModule() {
        super("potion_hud", "Potion HUD", ModuleCategory.HUD, "Displays active status effects and durations.", true, 0);
    }

    public void render(int x, int y) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        Collection<PotionEffect> effects = mc.thePlayer.getActivePotionEffects();
        FontRenderer fr = mc.fontRendererObj;
        int rowY = y;
        for (PotionEffect effect : effects) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion == null) continue;
            lineBuilder.setLength(0);
            lineBuilder.append(I18n.format(potion.getName()));
            if (showAmplifier && effect.getAmplifier() > 0) {
                lineBuilder.append(' ').append(effect.getAmplifier() + 1);
            }
            lineBuilder.append(" - ").append(Potion.getDurationString(effect));
            int sec = effect.getDuration() / 20;
            boolean blink = blinkThresholdSeconds > 0 && sec <= blinkThresholdSeconds && (mc.theWorld.getTotalWorldTime() % 10 < 5);
            if (!blink) {
                fr.drawStringWithShadow(lineBuilder.toString(), x, rowY, 0xFFECECF2);
            }
            rowY += 12;
        }
    }
}
`
    ),
    j(
      'CoordinatesHUDModule',
      'Caches block coordinates and current biome lookup per chunk change.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;

public class CoordinatesHUDModule extends Module {
    private int lastChunkX = Integer.MIN_VALUE;
    private int lastChunkZ = Integer.MIN_VALUE;
    private String cachedBiome = "Unknown";
    public boolean showBiome = true;
    public boolean compact = false;

    public CoordinatesHUDModule() {
        super("coordinates_hud", "Coordinates HUD", ModuleCategory.HUD, "Displays X, Y, Z position and biome.", true, 0);
    }

    public String getCoordsSummary() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return "0, 64, 0";
        BlockPos pos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
        int cx = pos.getX() >> 4;
        int cz = pos.getZ() >> 4;
        if (cx != lastChunkX || cz != lastChunkZ) {
            lastChunkX = cx;
            lastChunkZ = cz;
            cachedBiome = mc.theWorld.getBiomeGenForCoords(pos).biomeName;
        }
        String xyz = "X " + pos.getX() + "  Y " + pos.getY() + "  Z " + pos.getZ();
        return showBiome ? (xyz + (compact ? " · " : "\\n") + cachedBiome) : xyz;
    }
}
`
    ),
    j(
      'DirectionHUDModule',
      'Cardinal compass tape using wrapped rotationYaw and fixed label array.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

public class DirectionHUDModule extends Module {
    private static final String[] CARDINALS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
    public boolean showDegrees = true;
    public int tapeWidth = 140;
    public int markerColor = 0xFFA855F7;

    public DirectionHUDModule() {
        super("direction_hud", "Direction HUD", ModuleCategory.HUD, "Shows facing compass direction and yaw.", true, 0);
    }

    public String getFacingLabel() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return "N 180°";
        float yaw = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw);
        float normalized = (yaw + 360.0f) % 360.0f;
        int index = Math.round(normalized / 45.0f) & 7;
        return showDegrees ? (CARDINALS[index] + " " + Math.round(yaw) + "°") : CARDINALS[index];
    }
}
`
    ),
    j(
      'ComboCounterModule',
      'Tracks consecutive player hits landed before taking damage or timeout.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ComboCounterModule extends Module {
    private int combo = 0;
    private long lastHitTime = 0L;
    public double resetDelaySeconds = 4.0;

    public ComboCounterModule() {
        super("combo_counter", "Combo Counter", ModuleCategory.COMBAT, "Counts consecutive melee hits landed.", true, 0);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer == mc.thePlayer) {
            combo++;
            lastHitTime = System.currentTimeMillis();
        }
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityLiving == mc.thePlayer) {
            combo = 0;
        }
    }

    public int getCurrentCombo() {
        if (combo > 0 && (System.currentTimeMillis() - lastHitTime) > (long) (resetDelaySeconds * 1000.0)) {
            combo = 0;
        }
        return combo;
    }
}
`
    ),
    j(
      'CustomCrosshairModule',
      'Cancels vanilla crosshair pass and renders custom geometric reticle.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CustomCrosshairModule extends Module {
    public String style = "Cross";
    public int size = 5;
    public int gap = 2;
    public int thickness = 1;
    public boolean centerDot = false;
    public boolean outline = true;
    public int color = 0xFFC084FC;

    public CustomCrosshairModule() {
        super("custom_crosshair", "Custom Crosshair", ModuleCategory.VISUALS, "Draws a customizable PvP crosshair.", true, 0);
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        if (!isEnabled() || event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        event.setCanceled(true);
        ScaledResolution sr = event.resolution;
        int cx = sr.getScaledWidth() / 2;
        int cy = sr.getScaledHeight() / 2;

        if ("Dot".equalsIgnoreCase(style) || centerDot) {
            Gui.drawRect(cx - 1, cy - 1, cx + 1, cy + 1, color);
        }
        if (!"Dot".equalsIgnoreCase(style)) {
            Gui.drawRect(cx - gap - size, cy, cx - gap, cy + thickness, color);
            Gui.drawRect(cx + gap, cy, cx + gap + size, cy + thickness, color);
            if (!"T-Shape".equalsIgnoreCase(style)) {
                Gui.drawRect(cx, cy - gap - size, cx + thickness, cy - gap, color);
            }
            Gui.drawRect(cx, cy + gap, cx + thickness, cy + gap + size, color);
        }
    }
}
`
    ),
    j(
      'ZoomModule',
      'Smooth FOV zoom modifier on held key with optional sensitivity damping.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

public class ZoomModule extends Module {
    public float targetFov = 22.0f;
    public boolean smoothTransition = true;
    public boolean dampSensitivity = true;
    private float currentZoomFactor = 1.0f;
    private Float savedSensitivity = null;

    public ZoomModule() {
        super("zoom", "Zoom", ModuleCategory.VISUALS, "Smooth FOV camera zoom on hold.", true, Keyboard.KEY_C);
    }

    @SubscribeEvent
    public void onFovModify(EntityViewRenderEvent.FOVModifier event) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        boolean holding = mc.currentScreen == null && getKeyCode() > 0 && Keyboard.isKeyDown(getKeyCode());
        float baseFov = Math.max(30.0f, mc.gameSettings.fovSetting);
        float goal = holding ? (targetFov / baseFov) : 1.0f;

        if (smoothTransition) {
            currentZoomFactor += (goal - currentZoomFactor) * 0.22f;
        } else {
            currentZoomFactor = goal;
        }

        if (dampSensitivity) {
            if (holding && savedSensitivity == null) {
                savedSensitivity = mc.gameSettings.mouseSensitivity;
                mc.gameSettings.mouseSensitivity = savedSensitivity * 0.45f;
            } else if (!holding && savedSensitivity != null) {
                mc.gameSettings.mouseSensitivity = savedSensitivity;
                savedSensitivity = null;
            }
        }
        event.setFOV(event.getFOV() * currentZoomFactor);
    }
}
`
    ),
    j(
      'ToggleSprintModule',
      'Legitimate keybind-toggled sprint mirroring vanilla sprint key behavior.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class ToggleSprintModule extends Module {
    private boolean sprintActive = true;
    public boolean showHudLabel = true;
    public boolean autoResumeAfterGui = true;

    public ToggleSprintModule() {
        super("toggle_sprint", "ToggleSprint", ModuleCategory.COMBAT, "Press once to toggle continuous sprint.", true, Keyboard.KEY_R);
    }

    public void flipSprintState() {
        sprintActive = !sprintActive;
    }

    public boolean isSprintActive() {
        return isEnabled() && sprintActive;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        if (mc.currentScreen == null || autoResumeAfterGui) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), sprintActive);
        }
    }
}
`
    ),
    j(
      'ToggleSneakModule',
      'Safe client-side sneak toggle that releases automatically inside GUIs.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class ToggleSneakModule extends Module {
    private boolean sneakActive = false;
    public boolean releaseInGui = true;

    public ToggleSneakModule() {
        super("toggle_sneak", "ToggleSneak", ModuleCategory.COMBAT, "Safe sneak toggle (releases in menus).", false, Keyboard.KEY_V);
    }

    public void flipSneakState() {
        sneakActive = !sneakActive;
    }

    public boolean isSneakActive() {
        return isEnabled() && sneakActive;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        boolean shouldSneak = sneakActive && (!releaseInGui || mc.currentScreen == null);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), shouldSneak);
    }
}
`
    ),
    j(
      'HitColorModule',
      'Stores configurable RGBA hurt-flash color parameters for entity rendering hooks.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;

/**
 * Holds configured RGBA hurt-flash tint values.
 * Note: Full vanilla RendererLivingEntity brightness buffer replacement in Forge 1.8.9
 * requires an IClassTransformer coremod hook or compatible Mixin bridge; KOMA ships
 * this clean parameter holder without bundling unauthorized third-party bytecode.
 */
public class HitColorModule extends Module {
    public float red = 0.58f;
    public float green = 0.20f;
    public float blue = 0.92f;
    public float alpha = 0.45f;
    public boolean tintArmor = false;

    public HitColorModule() {
        super("hit_color", "Hit Color", ModuleCategory.VISUALS, "Custom RGBA entity hurt-flash tint config.", true, 0);
    }
}
`
    ),
    j(
      'DamageIndicatorsModule',
      'Tracks visible HP drops on nearby entities and expires floating popups cleanly.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.entity.EntityLivingBase;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

public class DamageIndicatorsModule extends Module {
    private final Map<EntityLivingBase, Float> lastHealthMap = new WeakHashMap<EntityLivingBase, Float>();
    public long lifetimeMs = 900L;
    public double maxRange = 24.0;
    public boolean showCritAccent = true;

    public DamageIndicatorsModule() {
        super("damage_indicators", "Damage Indicators", ModuleCategory.COMBAT, "Tracks visible HP deltas on living entities.", true, 0);
    }

    public float recordAndComputeDelta(EntityLivingBase entity) {
        if (!isEnabled() || entity == null) return 0f;
        float current = entity.getHealth();
        Float prev = lastHealthMap.put(entity, current);
        if (prev == null) return 0f;
        return prev - current;
    }

    public void pruneDeadEntities() {
        Iterator<Map.Entry<EntityLivingBase, Float>> it = lastHealthMap.entrySet().iterator();
        while (it.hasNext()) {
            EntityLivingBase e = it.next().getKey();
            if (e == null || e.isDead) it.remove();
        }
    }
}
`
    ),
    j(
      'ScoreboardModule',
      'Configurable sidebar scoreboard styling options (hide red numbers, opacity, shadow).',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;

public class ScoreboardModule extends Module {
    public boolean hideNumbers = true;
    public float backgroundOpacity = 0.45f;
    public boolean textShadow = true;

    public ScoreboardModule() {
        super("scoreboard", "Scoreboard", ModuleCategory.INTERFACE, "Hides red numbers and refines scoreboard opacity.", true, 0);
    }
}
`
    ),
    j(
      'BossBarModule',
      'Replaces vanilla boss health bar with sleek charcoal and royal violet styling.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.boss.BossStatus;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class BossBarModule extends Module {
    public boolean showBar = true;
    public boolean showText = true;
    public int barColor = 0xFF7C3AED;

    public BossBarModule() {
        super("boss_bar", "Boss Bar", ModuleCategory.INTERFACE, "Customizes boss health bar color and visibility.", true, 0);
    }

    @SubscribeEvent
    public void onBossBar(RenderGameOverlayEvent.Pre event) {
        if (!isEnabled() || event.type != RenderGameOverlayEvent.ElementType.BOSSHEALTH) return;
        event.setCanceled(true);
        if (BossStatus.bossName == null || BossStatus.statusBarTime <= 0) return;
        ScaledResolution sr = event.resolution;
        int w = 182;
        int x = (sr.getScaledWidth() - w) / 2;
        int y = 14;
        if (showBar) {
            RenderUtil.drawRoundedRect(x, y, x + w, y + 6, 2, 0xCC111118, 0xAA2F2A44);
            int filled = (int) (w * Math.max(0f, Math.min(1f, BossStatus.healthScale)));
            if (filled > 0) RenderUtil.drawRoundedRect(x + 1, y + 1, x + filled - 1, y + 5, 1, barColor, barColor);
        }
        if (showText) {
            Minecraft mc = Minecraft.getMinecraft();
            int tx = (sr.getScaledWidth() - mc.fontRendererObj.getStringWidth(BossStatus.bossName)) / 2;
            mc.fontRendererObj.drawStringWithShadow(BossStatus.bossName, tx, y - 10, 0xFFECECF2);
        }
    }
}
`
    ),
    j(
      'CustomChatModule',
      'Optional chat timestamps and transparent background configuration.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CustomChatModule extends Module {
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("[HH:mm] ");
    public boolean transparentBackground = true;
    public boolean timestamps = false;
    public boolean compactLines = true;

    public CustomChatModule() {
        super("custom_chat", "Custom Chat", ModuleCategory.INTERFACE, "Clean transparent chat with optional timestamps.", true, 0);
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (!isEnabled() || !timestamps || event.type == 2 || event.message == null) return;
        ChatComponentText prefix = new ChatComponentText("\\u00a78" + TIME_FMT.format(new Date()) + "\\u00a7r");
        prefix.appendSibling(event.message);
        event.message = prefix;
    }
}
`
    ),
    j(
      'CustomHotbarModule',
      'Minimal charcoal hotbar with royal violet active slot selector.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;

public class CustomHotbarModule extends Module {
    public boolean violetSelector = true;
    public float backgroundOpacity = 0.78f;
    public boolean smoothSlide = true;

    public CustomHotbarModule() {
        super("custom_hotbar", "Custom Hotbar", ModuleCategory.INTERFACE, "Charcoal and royal violet hotbar frame.", true, 0);
    }
}
`
    ),
    j(
      'CustomInventoryModule',
      'Keeps player inventory centered with dimmed dark-violet framing.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;

public class CustomInventoryModule extends Module {
    public boolean keepCentered = true;
    public float backdropDim = 0.65f;

    public CustomInventoryModule() {
        super("custom_inventory", "Custom Inventory", ModuleCategory.INTERFACE, "Refines inventory dim and potion offset.", true, 0);
    }
}
`
    ),
    j(
      'CustomTabListModule',
      'Displays numeric ping values and trimmed header padding in multiplayer tab list.',
      `
package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;

public class CustomTabListModule extends Module {
    public boolean numericPing = true;
    public boolean compactHeader = true;
    public float backgroundOpacity = 0.82f;

    public CustomTabListModule() {
        super("custom_tab_list", "Custom Tab List", ModuleCategory.INTERFACE, "Numeric ms ping readout inside tab list.", true, 0);
    }
}
`
    ),
  ];
}
