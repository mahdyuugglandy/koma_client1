package com.koma.client.gui.shader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Draws crisp vector-style 64x64 transparent PNG icons with linear filtering and color tinting.
 */
public final class IconRenderer {
    public static final ResourceLocation COMBAT = icon("combat");
    public static final ResourceLocation VISUALS = icon("visuals");
    public static final ResourceLocation HUD = icon("hud");
    public static final ResourceLocation PERFORMANCE = icon("performance");
    public static final ResourceLocation INTERFACE = icon("interface");
    public static final ResourceLocation SEARCH = icon("search");
    public static final ResourceLocation THEME = icon("theme");
    public static final ResourceLocation PROFILE = icon("profile");
    public static final ResourceLocation EDITOR = icon("editor");
    public static final ResourceLocation CUBE_3D = icon("cube3d");

    private IconRenderer() {}

    private static ResourceLocation icon(String name) {
        return new ResourceLocation("komaclient", "textures/icons/" + name + ".png");
    }

    public static void draw(ResourceLocation loc, float x, float y, float size, int argbColor) {
        float a = ((argbColor >>> 24) & 0xFF) / 255.0f;
        if (a <= 0.001f) a = 1.0f;
        float r = ((argbColor >>> 16) & 0xFF) / 255.0f;
        float g = ((argbColor >>> 8) & 0xFF) / 255.0f;
        float b = (argbColor & 0xFF) / 255.0f;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GlStateManager.color(r, g, b, a);
        GlStateManager.translate(x, y, 0.0f);
        Gui.drawModalRectWithCustomSizedTexture(0, 0, 0, 0, Math.round(size), Math.round(size), size, size);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
