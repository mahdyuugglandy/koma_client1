package com.koma.client.gui.shader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Hardware-accelerated frosted-glass backdrop blur shader (CSS backdrop-filter style)
 * for Minecraft 1.8.9.
 *
 * Uses a safe single-texture snapshot via glCopyTexSubImage2D + a 17-tap SDF-clipped
 * GLSL 1.20 Gaussian disk blur shader. Automatically falls back to a clean translucent
 * rounded fill if OpenGL 2.0 shaders, FBOs, or OptiFine FastRender are active.
 */
public final class BlurUtil {
    private static final String VERTEX_SRC =
        "#version 120\n" +
        "void main() {\n" +
        "    gl_TexCoord[0] = gl_MultiTexCoord0;\n" +
        "    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n" +
        "}\n";

    private static final String FRAGMENT_SRC =
        "#version 120\n" +
        "uniform sampler2D u_tex;\n" +
        "uniform vec2 u_resolution;\n" +
        "uniform vec2 u_size;\n" +
        "uniform float u_radius;\n" +
        "uniform float u_blurRadius;\n" +
        "uniform vec4 u_tint;\n" +
        "uniform float u_opacity;\n" +
        "float roundedSDF(vec2 p, vec2 halfSize, float r) {\n" +
        "    vec2 q = abs(p) - halfSize + r;\n" +
        "    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n" +
        "}\n" +
        "void main() {\n" +
        "    vec2 uvLocal = gl_TexCoord[0].st;\n" +
        "    vec2 halfSize = u_size * 0.5;\n" +
        "    vec2 p = uvLocal * u_size - halfSize;\n" +
        "    float d = roundedSDF(p, halfSize - 1.0, u_radius);\n" +
        "    float mask = (1.0 - smoothstep(-0.6, 0.8, d)) * u_opacity;\n" +
        "    if (mask <= 0.002) discard;\n" +
        "    vec2 screenUV = gl_FragCoord.xy / u_resolution;\n" +
        "    vec2 texel = u_blurRadius / u_resolution;\n" +
        "    vec3 sum = texture2D(u_tex, screenUV).rgb * 0.16;\n" +
        "    // Inner ring (8 taps)\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 1.0,  0.0) * texel * 0.55, 0.001, 0.999)).rgb * 0.065;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2(-1.0,  0.0) * texel * 0.55, 0.001, 0.999)).rgb * 0.065;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 0.0,  1.0) * texel * 0.55, 0.001, 0.999)).rgb * 0.065;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 0.0, -1.0) * texel * 0.55, 0.001, 0.999)).rgb * 0.065;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 0.707,  0.707) * texel * 0.55, 0.001, 0.999)).rgb * 0.055;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2(-0.707,  0.707) * texel * 0.55, 0.001, 0.999)).rgb * 0.055;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 0.707, -0.707) * texel * 0.55, 0.001, 0.999)).rgb * 0.055;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2(-0.707, -0.707) * texel * 0.55, 0.001, 0.999)).rgb * 0.055;\n" +
        "    // Outer ring (8 taps)\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 1.0,  0.0) * texel, 0.001, 0.999)).rgb * 0.045;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2(-1.0,  0.0) * texel, 0.001, 0.999)).rgb * 0.045;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 0.0,  1.0) * texel, 0.001, 0.999)).rgb * 0.045;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 0.0, -1.0) * texel, 0.001, 0.999)).rgb * 0.045;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 0.707,  0.707) * texel, 0.001, 0.999)).rgb * 0.045;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2(-0.707,  0.707) * texel, 0.001, 0.999)).rgb * 0.045;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2( 0.707, -0.707) * texel, 0.001, 0.999)).rgb * 0.045;\n" +
        "    sum += texture2D(u_tex, clamp(screenUV + vec2(-0.707, -0.707) * texel, 0.001, 0.999)).rgb * 0.045;\n" +
        "    vec3 col = mix(sum, u_tint.rgb, u_tint.a);\n" +
        "    gl_FragColor = vec4(col, mask);\n" +
        "}\n";

    private static boolean initialized = false;
    private static boolean supported = false;
    private static int programId = 0;

    private static int uTex, uResolution, uSize, uRadius, uBlurRadius, uTint, uOpacity;
    private static int bgTexId = -1;
    private static int texWidth = 0;
    private static int texHeight = 0;

    private static boolean fastRenderChecked = false;
    private static Field fastRenderField = null;

    private BlurUtil() {}

    private static void ensureInit() {
        if (initialized) return;
        initialized = true;
        try {
            if (!OpenGlHelper.isFramebufferEnabled() || !GLContext.getCapabilities().OpenGL20) {
                supported = false;
                return;
            }
            int vert = compileShader(GL20.GL_VERTEX_SHADER, VERTEX_SRC);
            int frag = compileShader(GL20.GL_FRAGMENT_SHADER, FRAGMENT_SRC);
            if (vert == 0 || frag == 0) {
                supported = false;
                return;
            }
            programId = GL20.glCreateProgram();
            GL20.glAttachShader(programId, vert);
            GL20.glAttachShader(programId, frag);
            GL20.glLinkProgram(programId);
            GL20.glDeleteShader(vert);
            GL20.glDeleteShader(frag);

            if (GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                GL20.glDeleteProgram(programId);
                programId = 0;
                supported = false;
                return;
            }

            uTex = GL20.glGetUniformLocation(programId, "u_tex");
            uResolution = GL20.glGetUniformLocation(programId, "u_resolution");
            uSize = GL20.glGetUniformLocation(programId, "u_size");
            uRadius = GL20.glGetUniformLocation(programId, "u_radius");
            uBlurRadius = GL20.glGetUniformLocation(programId, "u_blurRadius");
            uTint = GL20.glGetUniformLocation(programId, "u_tint");
            uOpacity = GL20.glGetUniformLocation(programId, "u_opacity");
            supported = true;
        } catch (Throwable ignored) {
            supported = false;
        }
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

    private static boolean isOptiFineFastRender() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return false;
        if (!fastRenderChecked) {
            fastRenderChecked = true;
            try {
                fastRenderField = mc.gameSettings.getClass().getDeclaredField("ofFastRender");
                fastRenderField.setAccessible(true);
            } catch (Throwable ignored) {
                fastRenderField = null;
            }
        }
        if (fastRenderField == null) return false;
        try {
            return fastRenderField.getBoolean(mc.gameSettings);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean captureBackdrop(int w, int h) {
        if (w <= 0 || h <= 0) return false;
        try {
            if (bgTexId == -1) {
                bgTexId = GL11.glGenTextures();
            }
            GlStateManager.bindTexture(bgTexId);
            if (texWidth != w || texHeight != h) {
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0,
                        GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
                texWidth = w;
                texHeight = h;
            }
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, w, h);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Captures the scene currently rendered behind the panel and draws an anti-aliased
     * rounded frosted-glass panel using GLSL blur. Falls back cleanly to RoundedShader.
     */
    public static void drawFrostedRoundedRect(float x, float y, float w, float h, float radius,
                                              float blurRadius, int tintColor, float opacity) {
        if (w <= 0 || h <= 0 || opacity <= 0.01f) return;
        ensureInit();
        Minecraft mc = Minecraft.getMinecraft();

        if (!supported || isOptiFineFastRender() || !captureBackdrop(mc.displayWidth, mc.displayHeight)) {
            int fallbackAlpha = Math.min(255, Math.round(opacity * 238.0f));
            int fallback = (fallbackAlpha << 24) | (tintColor & 0x00FFFFFF);
            RoundedShader.drawRounded(x, y, w, h, radius, fallback);
            return;
        }

        try {
            float ta = ((tintColor >>> 24) & 0xFF) / 255.0f;
            float tr = ((tintColor >>> 16) & 0xFF) / 255.0f;
            float tg = ((tintColor >>> 8) & 0xFF) / 255.0f;
            float tb = (tintColor & 0xFF) / 255.0f;

            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.enableTexture2D();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

            OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
            GlStateManager.bindTexture(bgTexId);

            GL20.glUseProgram(programId);
            GL20.glUniform1i(uTex, 0);
            GL20.glUniform2f(uResolution, (float) mc.displayWidth, (float) mc.displayHeight);
            GL20.glUniform2f(uSize, w, h);
            GL20.glUniform1f(uRadius, Math.min(radius, Math.min(w, h) * 0.5f));
            GL20.glUniform1f(uBlurRadius, Math.max(1.0f, blurRadius));
            GL20.glUniform4f(uTint, tr, tg, tb, ta);
            GL20.glUniform1f(uOpacity, Math.max(0.0f, Math.min(1.0f, opacity)));

            GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(0.0f, 0.0f); GL11.glVertex2f(x, y);
            GL11.glTexCoord2f(0.0f, 1.0f); GL11.glVertex2f(x, y + h);
            GL11.glTexCoord2f(1.0f, 1.0f); GL11.glVertex2f(x + w, y + h);
            GL11.glTexCoord2f(1.0f, 0.0f); GL11.glVertex2f(x + w, y);
            GL11.glEnd();

            GL20.glUseProgram(0);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        } catch (Throwable ignored) {
            GL20.glUseProgram(0);
            supported = false;
            int fallbackAlpha = Math.min(255, Math.round(opacity * 238.0f));
            int fallback = (fallbackAlpha << 24) | (tintColor & 0x00FFFFFF);
            RoundedShader.drawRounded(x, y, w, h, radius, fallback);
        }
    }
}
