package com.koma.client.module.impl;

import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;

/**
 * Displays X, Y, Z player coordinates and cached biome name with SDF glass styling and JetBrains Mono numbers.
 */
public class CoordinatesHUDModule extends Module {
    public final ModuleSetting showBiome = addSetting(ModuleSetting.bool("biome", "Show Biome", true));
    public final ModuleSetting compact = addSetting(ModuleSetting.bool("compact", "One-Line Mode", false));
    public final ModuleSetting drawBg = addSetting(ModuleSetting.bool("bg", "Background Box", true));

    private int lastChunkX = Integer.MIN_VALUE;
    private int lastChunkZ = Integer.MIN_VALUE;
    private String cachedBiome = "Unknown";

    public CoordinatesHUDModule() {
        super("coordinates_hud", "Coordinates", ModuleCategory.HUD, "Displays X, Y, Z position and biome.", true, 0);
    }

    public void render(int x, int y, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;

        int px = (int) Math.floor(mc.thePlayer.posX);
        int py = (int) Math.floor(mc.thePlayer.posY);
        int pz = (int) Math.floor(mc.thePlayer.posZ);
        int cx = px >> 4;
        int cz = pz >> 4;

        if (cx != lastChunkX || cz != lastChunkZ) {
            lastChunkX = cx;
            lastChunkZ = cz;
            cachedBiome = mc.theWorld.getBiomeGenForCoords(new BlockPos(px, py, pz)).biomeName;
        }

        KomaFontRenderer mono = KomaFonts.mono();
        KomaFontRenderer small = KomaFonts.small();
        int fg = ColorUtil.withAlpha(ColorUtil.TEXT_PRIMARY, Math.max(0.5f, alpha));
        int muted = ColorUtil.withAlpha(ColorUtil.ACCENT_SOFT, Math.max(0.5f, alpha));

        if (compact.getBoolean()) {
            String line = showBiome.getBoolean()
                    ? (px + ", " + py + ", " + pz + "  ·  " + cachedBiome)
                    : (px + ", " + py + ", " + pz);
            float w = mono.getStringWidth(line) + 14.0f;
            if (drawBg.getBoolean()) {
                RoundedShader.drawRoundedGradientBorder(x, y, w, 16.0f, 5.5f,
                        ColorUtil.withAlpha(0x131320, alpha * 0.84f),
                        ColorUtil.withAlpha(0x0B0B14, alpha * 0.88f),
                        0.9f, ColorUtil.withAlpha(0xFFFFFF, alpha * 0.11f));
            }
            mono.drawStringWithShadow(line, x + 7.0f, y + (16.0f - mono.getHeight()) * 0.5f + 0.5f, fg);
        } else {
            String l1 = "X  " + px;
            String l2 = "Y  " + py;
            String l3 = "Z  " + pz;
            float w = Math.max(mono.getStringWidth(l1), Math.max(mono.getStringWidth(l2), mono.getStringWidth(l3)));
            if (showBiome.getBoolean()) w = Math.max(w, small.getStringWidth(cachedBiome));
            float boxW = w + 16.0f;
            float h = showBiome.getBoolean() ? 45.0f : 34.0f;
            if (drawBg.getBoolean()) {
                RoundedShader.drawRoundedGradientBorder(x, y, boxW, h, 6.0f,
                        ColorUtil.withAlpha(0x131320, alpha * 0.84f),
                        ColorUtil.withAlpha(0x0B0B14, alpha * 0.88f),
                        0.9f, ColorUtil.withAlpha(0xFFFFFF, alpha * 0.11f));
            }
            mono.drawStringWithShadow(l1, x + 8.0f, y + 5.0f, fg);
            mono.drawStringWithShadow(l2, x + 8.0f, y + 14.5f, fg);
            mono.drawStringWithShadow(l3, x + 8.0f, y + 24.0f, fg);
            if (showBiome.getBoolean()) {
                small.drawStringWithShadow(cachedBiome, x + 8.0f, y + 34.0f, muted);
            }
        }
    }
}
