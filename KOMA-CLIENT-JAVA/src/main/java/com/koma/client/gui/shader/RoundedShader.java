package com.koma.client.gui.shader;

import com.koma.client.util.RenderUtil;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

/**
 * Hardware-accelerated GLSL 1.20 SDF Rounded Rectangle, Gradient, Border, and Glow shader.
 * Gives KOMA CLIENT razor-sharp CSS-quality corners and shadows inside Minecraft 1.8.9,
 * with automatic fallback to RenderUtil if OpenGL 2.0 shaders are unavailable.
 */
public final class RoundedShader {
    private static final String VERTEX_SRC =
        "#version 120\n" +
        "void main() {\n" +
        "    gl_TexCoord[0] = gl_MultiTexCoord0;\n" +
        "    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n" +
        "}\n";

    private static final String FRAGMENT_SRC =
        "#version 120\n" +
        "uniform vec2 u_size;\n" +
        "uniform float u_radius;\n" +
        "uniform float u_borderWidth;\n" +
        "uniform vec4 u_colorTop;\n" +
        "uniform vec4 u_colorBottom;\n" +
        "uniform vec4 u_borderColor;\n" +
        "float roundedSDF(vec2 p, vec2 halfSize, float r) {\n" +
        "    vec2 q = abs(p) - halfSize + r;\n" +
        "    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n" +
        "}\n" +
        "void main() {\n" +
        "    vec2 uv = gl_TexCoord[0].st;\n" +
        "    vec2 halfSize = u_size * 0.5;\n" +
        "    vec2 p = uv * u_size - halfSize;\n" +
        "    float d = roundedSDF(p, halfSize - 1.0, u_radius);\n" +
        "    float outerAlpha = 1.0 - smoothstep(-0.6, 0.8, d);\n" +
        "    vec4 fill = mix(u_colorTop, u_colorBottom, clamp(uv.y, 0.0, 1.0));\n" +
        "    if (u_borderWidth > 0.01) {\n" +
        "        float borderMask = smoothstep(-u_borderWidth - 0.7, -u_borderWidth + 0.5, d);\n" +
        "        vec4 col = mix(fill, u_borderColor, borderMask);\n" +
        "        gl_FragColor = vec4(col.rgb, col.a * outerAlpha);\n" +
        "    } else {\n" +
        "        gl_FragColor = vec4(fill.rgb, fill.a * outerAlpha);\n" +
        "    }\n" +
        "}\n";

    private static final String GLOW_FRAG_SRC =
        "#version 120\n" +
        "uniform vec2 u_size;\n" +
        "uniform float u_radius;\n" +
        "uniform float u_softness;\n" +
        "uniform vec4 u_color;\n" +
        "float roundedSDF(vec2 p, vec2 halfSize, float r) {\n" +
        "    vec2 q = abs(p) - halfSize + r;\n" +
        "    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n" +
        "}\n" +
        "void main() {\n" +
        "    vec2 uv = gl_TexCoord[0].st;\n" +
        "    vec2 halfSize = u_size * 0.5;\n" +
        "    vec2 p = uv * u_size - halfSize;\n" +
        "    float d = roundedSDF(p, halfSize - u_softness, u_radius);\n" +
        "    float a = 1.0 - smoothstep(-u_softness * 0.2, u_softness, d);\n" +
        "    a = a * a;\n" +
        "    gl_FragColor = vec4(u_color.rgb, u_color.a * a);\n" +
        "}\n";

    private static boolean initialized = false;
    private static boolean supported = false;
    private static int programId = 0;
    private static int glowProgramId = 0;

    private static int uSize, uRadius, uBorderWidth, uColorTop, uColorBottom, uBorderColor;
    private static int gSize, gRadius, gSoftness, gColor;

    private RoundedShader() {}

    private static void ensureInit() {
        if (initialized) return;
        initialized = true;
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                supported = false;
                return;
            }
            programId = linkProgram(VERTEX_SRC, FRAGMENT_SRC);
            glowProgramId = linkProgram(VERTEX_SRC, GLOW_FRAG_SRC);
            if (programId != 0 && glowProgramId != 0) {
                uSize = GL20.glGetUniformLocation(programId, "u_size");
                uRadius = GL20.glGetUniformLocation(programId, "u_radius");
                uBorderWidth = GL20.glGetUniformLocation(programId, "u_borderWidth");
                uColorTop = GL20.glGetUniformLocation(programId, "u_colorTop");
                uColorBottom = GL20.glGetUniformLocation(programId, "u_colorBottom");
                uBorderColor = GL20.glGetUniformLocation(programId, "u_borderColor");

                gSize = GL20.glGetUniformLocation(glowProgramId, "u_size");
                gRadius = GL20.glGetUniformLocation(glowProgramId, "u_radius");
                gSoftness = GL20.glGetUniformLocation(glowProgramId, "u_softness");
                gColor = GL20.glGetUniformLocation(glowProgramId, "u_color");
                supported = true;
            }
        } catch (Throwable ignored) {
            supported = false;
        }
    }

    private static int linkProgram(String vertSrc, String fragSrc) {
        int vert = compileShader(GL20.GL_VERTEX_SHADER, vertSrc);
        int frag = compileShader(GL20.GL_FRAGMENT_SHADER, fragSrc);
        if (vert == 0 || frag == 0) return 0;

        int prog = GL20.glCreateProgram();
        GL20.glAttachShader(prog, vert);
        GL20.glAttachShader(prog, frag);
        GL20.glLinkProgram(prog);
        GL20.glDeleteShader(vert);
        GL20.glDeleteShader(frag);

        if (GL20.glGetProgrami(prog, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            GL20.glDeleteProgram(prog);
            return 0;
        }
        return prog;
    }

    private static int compileShader(int type, String src) {
        int id = GL20.glCreateShader(type);
        GL20.glShaderSource(id, src);
        GL20.glCompileShader(id);
        if (GL20.glGetShaderi(id, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            GL20.glDeleteShader(id);
            return 0;
        }
        return id;
    }

    public static void drawRounded(float x, float y, float w, float h, float radius, int fillColor) {
        drawRoundedGradientBorder(x, y, w, h, radius, fillColor, fillColor, 0.0f, 0);
    }

    public static void drawRoundedBorder(float x, float y, float w, float h, float radius, int fillColor, float borderW, int borderColor) {
        drawRoundedGradientBorder(x, y, w, h, radius, fillColor, fillColor, borderW, borderColor);
    }

    public static void drawRoundedGradientBorder(float x, float y, float w, float h, float radius,
                                                 int topColor, int bottomColor, float borderW, int borderColor) {
        if (w <= 0 || h <= 0) return;
        ensureInit();
        if (!supported) {
            RenderUtil.drawRoundedRect(x, y, x + w, y + h, radius, topColor);
            if (borderW > 0.0f) {
                RenderUtil.drawRoundedOutline(x, y, x + w, y + h, radius, borderW, borderColor);
            }
            return;
        }

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

        GL20.glUseProgram(programId);
        GL20.glUniform2f(uSize, w, h);
        GL20.glUniform1f(uRadius, Math.min(radius, Math.min(w, h) * 0.5f));
        GL20.glUniform1f(uBorderWidth, borderW);
        setUniformColor(uColorTop, topColor);
        setUniformColor(uColorBottom, bottomColor);
        setUniformColor(uBorderColor, borderColor);

        emitQuad(x, y, w, h);

        GL20.glUseProgram(0);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    public static void drawGlow(float x, float y, float w, float h, float radius, float softness, int color) {
        if (w <= 0 || h <= 0) return;
        ensureInit();
        if (!supported) {
            RenderUtil.drawSoftGlow(x, y, x + w, y + h, radius, 5, color, ((color >>> 24) & 0xFF) / 255.0f);
            return;
        }

        float pad = softness;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

        GL20.glUseProgram(glowProgramId);
        GL20.glUniform2f(gSize, w + pad * 2.0f, h + pad * 2.0f);
        GL20.glUniform1f(gRadius, radius);
        GL20.glUniform1f(gSoftness, softness);
        setUniformColor(gColor, color);

        emitQuad(x - pad, y - pad, w + pad * 2.0f, h + pad * 2.0f);

        GL20.glUseProgram(0);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    /**
     * Razor-sharp animated pill toggle switch matching the KOMA web studio controls.
     */
    public static void drawTogglePill(float x, float y, float w, float h, float progress, int accentColor) {
        float t = Math.max(0.0f, Math.min(1.0f, progress));
        float r = h * 0.5f;
        int trackOff = 0xFF1F1E30;
        int trackColor = lerpArgb(trackOff, accentColor, t);
        int borderColor = lerpArgb(0xFF34314B, 0xCCEDE9FE, t);

        if (t > 0.05f) {
            drawGlow(x, y, w, h, r, 4.5f, withAlpha(accentColor, 0.42f * t));
        }
        drawRoundedBorder(x, y, w, h, r, trackColor, 0.9f, borderColor);

        float knobSize = h - 4.0f;
        float knobX = x + 2.0f + (w - knobSize - 4.0f) * t;
        float knobY = y + 2.0f;
        drawRounded(knobX, knobY, knobSize, knobSize, knobSize * 0.5f, lerpArgb(0xFFD1D5DB, 0xFFFFFFFF, t));
    }

    /**
     * Smooth SDF progress slider with glowing fill and circular thumb.
     */
    public static void drawSliderBar(float x, float y, float w, float h, float progress, int accentColor, int accentSoft) {
        float t = Math.max(0.0f, Math.min(1.0f, progress));
        float r = h * 0.5f;
        drawRoundedBorder(x, y, w, h, r, 0xFF1B1A2B, 0.6f, 0xFF2D2A44);

        float fillW = Math.max(h, w * t);
        if (t > 0.01f) {
            drawRoundedGradientBorder(x, y, fillW, h, r, accentSoft, accentColor, 0.0f, 0);
        }

        float thumbSize = h + 5.5f;
        float thumbX = x + (w - thumbSize) * t;
        float thumbY = y - (thumbSize - h) * 0.5f;
        drawGlow(thumbX, thumbY, thumbSize, thumbSize, thumbSize * 0.5f, 4.0f, withAlpha(accentSoft, 0.5f));
        drawRoundedBorder(thumbX, thumbY, thumbSize, thumbSize, thumbSize * 0.5f, 0xFFFFFFFF, 1.0f, accentColor);
    }

    private static int withAlpha(int argb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    private static int lerpArgb(int c1, int c2, float t) {
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = Math.round(a1 + (a2 - a1) * t);
        int r = Math.round(r1 + (r2 - r1) * t);
        int g = Math.round(g1 + (g2 - g1) * t);
        int b = Math.round(b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static void setUniformColor(int loc, int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        GL20.glUniform4f(loc, r, g, b, a);
    }

    private static void emitQuad(float x, float y, float w, float h) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 0.0f); GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0.0f, 1.0f); GL11.glVertex2f(x, y + h);
        GL11.glTexCoord2f(1.0f, 1.0f); GL11.glVertex2f(x + w, y + h);
        GL11.glTexCoord2f(1.0f, 0.0f); GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }
}
