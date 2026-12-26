package com.koma.client.gui;

import com.koma.client.KomaClient;
import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.BlurUtil;
import com.koma.client.gui.shader.IconRenderer;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.hud.HudEditorScreen;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.module.impl.PerformanceModule;
import com.koma.client.perf.PerformanceManager;
import com.koma.client.perf.PerformancePreset;
import com.koma.client.util.ColorUtil;
import com.koma.client.util.I18nKoma;
import com.koma.client.util.KeybindUtil;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * KOMA CLIENT 4.0 — Crisp Flat 2D Modern ClickGUI (Zero 3D warp, pixel-exact hitboxes).
 *
 * Features:
 * - Clean Lunar/Linear-inspired obsidian glass 3-zone layout (Sidebar, 2-Column Grid, Inspector)
 * - Full Bilingual EN / FA (Persian RTL mirroring + Vazirmatn font!)
 * - Favorites (★ star pinning) + All Modules + 5 Categories + instant search
 * - Live FPS / frame-time / RAM header + Theme color swatches + Profile switcher + HUD Editor
 * - Razor-sharp scissor-clipped smooth scrolling, SDF animated pill toggles, glowing sliders
 */
public class KomaClickGui extends GuiScreen {
    private static final ResourceLocation KOMA_LOGO = new ResourceLocation("komaclient", "textures/gui/koma_logo.png");
    private static final String FILTER_ALL = "__ALL__";
    private static final String FILTER_FAV = "__FAV__";

    private String navFilter = FILTER_ALL; // FILTER_ALL, FILTER_FAV, or ModuleCategory.name()
    private Module selectedModule = null;
    private boolean bindingKey = false;
    private GuiTextField searchField;

    private int px, py, pw, ph;
    private float scrollTarget = 0.0f;
    private float scrollCurrent = 0.0f;
    private float openProgress = 0.0f;
    private long lastFrameNanos = 0L;
    private final Map<String, Float> toggleAnim = new HashMap<String, Float>();

    private ModuleSetting draggingSlider = null;
    private int dragSliderX = 0;
    private int dragSliderW = 80;

    @Override
    public void initGui() {
        pw = Math.min(720, width - 24);
        ph = Math.min(430, height - 24);
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        searchField = new GuiTextField(0, fontRendererObj, px + pw - 240, py + 14, 130, 18);
        searchField.setMaxStringLength(36);
        searchField.setEnableBackgroundDrawing(false);

        PerformanceModule perf = KomaClient.INSTANCE.moduleManager.getModule(PerformanceModule.class);
        if (perf != null) perf.pullFromManager();

        if (selectedModule == null) {
            List<Module> defaults = getFilteredModules();
            if (!defaults.isEmpty()) selectedModule = defaults.get(0);
        }
        openProgress = 0.0f;
        lastFrameNanos = System.nanoTime();
    }

    private List<Module> getFilteredModules() {
        String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        List<Module> result = new ArrayList<Module>();
        for (Module m : KomaClient.INSTANCE.moduleManager.getModules()) {
            if (q.length() > 0) {
                String faName = I18nKoma.moduleName(m.getId(), m.getName()).toLowerCase();
                if (m.getName().toLowerCase().contains(q)
                        || faName.contains(q)
                        || m.getDescription().toLowerCase().contains(q)
                        || m.getCategory().getDisplayName().toLowerCase().contains(q)) {
                    result.add(m);
                }
            } else if (FILTER_ALL.equals(navFilter)) {
                result.add(m);
            } else if (FILTER_FAV.equals(navFilter)) {
                if (KomaClient.INSTANCE.isFavorite(m.getId())) result.add(m);
            } else if (m.getCategory().name().equals(navFilter)) {
                result.add(m);
            }
        }
        return result;
    }

    private ResourceLocation categoryIcon(ModuleCategory cat) {
        if (cat == ModuleCategory.COMBAT) return IconRenderer.COMBAT;
        if (cat == ModuleCategory.VISUALS) return IconRenderer.VISUALS;
        if (cat == ModuleCategory.HUD) return IconRenderer.HUD;
        if (cat == ModuleCategory.PERFORMANCE) return IconRenderer.PERFORMANCE;
        return IconRenderer.INTERFACE;
    }

    private int sidebarX() {
        return I18nKoma.isRtl() ? (px + pw - 142) : px;
    }

    private int gridX() {
        return I18nKoma.isRtl() ? (px + 210) : (px + 150);
    }

    private int gridW() {
        return pw - 368;
    }

    private int inspX() {
        return I18nKoma.isRtl() ? (px + 12) : (px + pw - 208);
    }

    private int inspW() {
        return 196;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scrollTarget -= (wheel > 0 ? 34.0f : -34.0f);
            scrollTarget = Math.max(0.0f, scrollTarget);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = System.nanoTime();
        float dt = lastFrameNanos == 0L ? 0.016f : Math.min(0.06f, (now - lastFrameNanos) / 1000000000.0f);
        lastFrameNanos = now;

        openProgress = Math.min(1.0f, openProgress + dt * 7.0f);
        float ease = 1.0f - (float) Math.pow(1.0f - openProgress, 3.0);
        scrollCurrent += (scrollTarget - scrollCurrent) * Math.min(1.0f, dt * 15.0f);

        if (draggingSlider != null) {
            float ratio = (mouseX - dragSliderX) / (float) Math.max(1, dragSliderW);
            ratio = Math.max(0.0f, Math.min(1.0f, ratio));
            draggingSlider.setNumber(draggingSlider.getMin() + ratio * (draggingSlider.getMax() - draggingSlider.getMin()));
            onSettingChanged();
        }

        boolean rtl = I18nKoma.isRtl();
        KomaFontRenderer fHead = KomaFonts.heading();
        KomaFontRenderer fBody = KomaFonts.body();
        KomaFontRenderer fSmall = KomaFonts.small();
        KomaFontRenderer fMono = KomaFonts.mono();

        // Clean dark scrim (non-purple obsidian-slate)
        RenderUtil.drawVerticalGradient(0, 0, width, height,
                ColorUtil.withAlpha(0x05080D, 0.58f * ease),
                ColorUtil.withAlpha(0x0A101A, 0.70f * ease));

        // Subtle crisp scale-in WITHOUT any 3D skew/tilt
        float cx = width * 0.5f;
        float cy = height * 0.5f;
        float scale = 0.96f + 0.04f * ease;
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, cy, 0.0f);
        GlStateManager.scale(scale, scale, 1.0f);
        GlStateManager.translate(-cx, -cy, 0.0f);

        // Deep soft shadow + frosted flat glass panel
        RoundedShader.drawGlow(px, py + 4, pw, ph, 14.0f, 18.0f, ColorUtil.withAlpha(0x000000, 0.62f * ease));
        BlurUtil.drawFrostedRoundedRect(px, py, pw, ph, 13.0f, 12.0f,
                ColorUtil.withAlpha(0x0A0E16, 0.88f), ease);

        // Crisp neutral slate rim with ultra-clean top highlight
        RoundedShader.drawRoundedGradientBorder(px, py, pw, ph, 13.0f,
                ColorUtil.withAlpha(0x111827, 0.55f * ease),
                ColorUtil.withAlpha(0x090D14, 0.72f * ease),
                1.0f, ColorUtil.withAlpha(0xFFFFFF, 0.13f * ease));

        // Subtle sidebar background surface separation
        int sbX = sidebarX();
        RoundedShader.drawRounded(sbX + 1, py + 1, 140, ph - 2, 12.0f, ColorUtil.withAlpha(0x0D121C, 0.65f * ease));

        // Hairline dividers
        Gui.drawRect(px + 12, py + 46, px + pw - 12, py + 47, ColorUtil.withAlpha(0xFFFFFF, 0.07f * ease));
        int sepX = rtl ? (sbX - 1) : (sbX + 141);
        Gui.drawRect(sepX, py + 47, sepX + 1, py + ph - 10, ColorUtil.withAlpha(0xFFFFFF, 0.07f * ease));

        // Header: Brand Logo + Wordmark
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(1.0F, 1.0F, 1.0F, ease);
        mc.getTextureManager().bindTexture(KOMA_LOGO);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        Gui.drawModalRectWithCustomSizedTexture(px + 14, py + 11, 0, 0, 24, 24, 24, 24);
        GlStateManager.disableBlend();

        fHead.drawString("KOMA", px + 44, py + 11, ColorUtil.TEXT_PRIMARY);
        fHead.drawString("4.0", px + 44 + fHead.getStringWidth("KOMA "), py + 11, ColorUtil.ACCENT_VIOLET);

        PerformanceManager pm = KomaClient.INSTANCE.performanceManager;
        String stats = Minecraft.getDebugFPS() + " FPS · " + String.format("%.1fms", pm.getAverageFrameTimeMs())
                + " · " + pm.getUsedMemoryMb() + "MB";
        fMono.drawString(stats, px + 44, py + 26, ColorUtil.TEXT_DIM);

        // Header Right: Search bar + Language Toggle + Close button
        int closeX = px + pw - 34;
        boolean closeHov = inside(mouseX, mouseY, closeX, py + 13, 22, 22);
        RoundedShader.drawRoundedBorder(closeX, py + 13, 22, 22, 6.5f,
                closeHov ? 0xE63B1722 : ColorUtil.withAlpha(0x161E2C, 0.85f),
                0.9f, closeHov ? 0xCCEF4444 : ColorUtil.withAlpha(0xFFFFFF, 0.10f));
        fBody.drawCenteredString("\u2715", closeX + 11, py + 19.0f, closeHov ? 0xFFFCA5A5 : ColorUtil.TEXT_MUTED);

        int langX = closeX - 54;
        boolean langHov = inside(mouseX, mouseY, langX, py + 13, 48, 22);
        RoundedShader.drawRoundedBorder(langX, py + 13, 48, 22, 6.5f,
                rtl ? ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, 0.45f) : (langHov ? 0xE61E293B : ColorUtil.withAlpha(0x161E2C, 0.85f)),
                0.9f, rtl ? ColorUtil.ACCENT_VIOLET : ColorUtil.withAlpha(0xFFFFFF, 0.10f));
        fSmall.drawCenteredString(rtl ? "FA | EN" : "EN | \u0641\u0627", langX + 24, py + 19.5f, 0xFFFFFFFF);

        int searchW = 166;
        int searchX = langX - searchW - 8;
        int searchY = py + 13;
        boolean sFocus = searchField.isFocused();
        RoundedShader.drawRoundedBorder(searchX, searchY, searchW, 22, 7.0f,
                ColorUtil.withAlpha(0x121926, 0.94f),
                1.0f, sFocus ? ColorUtil.ACCENT_VIOLET : ColorUtil.withAlpha(0xFFFFFF, 0.10f));
        IconRenderer.draw(IconRenderer.SEARCH, searchX + 7, searchY + 5.5f, 11,
                sFocus ? ColorUtil.ACCENT_SOFT : ColorUtil.TEXT_DIM);

        String q = searchField.getText();
        if (q.length() == 0 && !sFocus) {
            fSmall.drawString(I18nKoma.tr("SEARCH", "Search modules..."), searchX + 22, searchY + 6.8f, ColorUtil.TEXT_DIM);
        } else {
            fBody.drawString(q, searchX + 22, searchY + 6.0f, ColorUtil.TEXT_PRIMARY);
            if (sFocus && ((now / 450000000L) & 1L) == 0L) {
                float caretX = searchX + 22 + fBody.getStringWidth(q) + 1.0f;
                RenderUtil.drawFloatRect(caretX, searchY + 5.5f, caretX + 1.0f, searchY + 16.5f, ColorUtil.ACCENT_VIOLET);
            }
        }

        // Sidebar navigation items
        int navY = py + 56;
        drawNavItem(sbX + 10, navY, 120, 23, null, FILTER_ALL, I18nKoma.tr("ALL", "All Modules"),
                KomaClient.INSTANCE.moduleManager.getModules().size(), mouseX, mouseY, q, fSmall, fMono, rtl);
        navY += 26;
        drawNavItem(sbX + 10, navY, 120, 23, null, FILTER_FAV, "\u2605 " + I18nKoma.tr("FAVORITES", "Favorites"),
                KomaClient.INSTANCE.getFavoriteCount(), mouseX, mouseY, q, fSmall, fMono, rtl);
        navY += 32;

        if (rtl) {
            fSmall.drawRightString(I18nKoma.tr("CATEGORIES", "CATEGORIES"), sbX + 128, navY - 8, ColorUtil.TEXT_DIM);
        } else {
            fSmall.drawString(I18nKoma.tr("CATEGORIES", "CATEGORIES"), sbX + 14, navY - 8, ColorUtil.TEXT_DIM);
        }
        navY += 4;
        for (ModuleCategory cat : ModuleCategory.values()) {
            drawNavItem(sbX + 10, navY, 120, 25, categoryIcon(cat), cat.name(), I18nKoma.category(cat),
                    KomaClient.INSTANCE.moduleManager.getByCategory(cat).size(), mouseX, mouseY, q, fSmall, fMono, rtl);
            navY += 29;
        }

        // Sidebar bottom quick tools (Theme swatches, Profile, Perf Preset, HUD Editor)
        int btnY = py + ph - 122;
        drawSidebarChip(sbX + 10, btnY, 120, 22, IconRenderer.THEME,
                ColorUtil.getThemeName(), ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.45f), false,
                inside(mouseX, mouseY, sbX + 10, btnY, 120, 22), fSmall, rtl);
        drawSidebarChip(sbX + 10, btnY + 26, 120, 22, IconRenderer.PROFILE,
                shortProfileName(), ColorUtil.withAlpha(0xFFFFFF, 0.08f), false,
                inside(mouseX, mouseY, sbX + 10, btnY + 26, 120, 22), fSmall, rtl);
        drawSidebarChip(sbX + 10, btnY + 52, 120, 22, IconRenderer.PERFORMANCE,
                pm.preset.name() + " FPS", ColorUtil.withAlpha(0xFFFFFF, 0.08f), false,
                inside(mouseX, mouseY, sbX + 10, btnY + 52, 120, 22), fSmall, rtl);
        drawSidebarChip(sbX + 10, btnY + 82, 120, 28, IconRenderer.EDITOR,
                I18nKoma.tr("HUD_EDITOR", "HUD Editor"), ColorUtil.ACCENT_SOFT, true,
                inside(mouseX, mouseY, sbX + 10, btnY + 82, 120, 28), fBody, rtl);

        // Center 2-Column Module Grid (exact flat scissor clipping!)
        int gx = gridX();
        int gw = gridW();
        int gy = py + 56;
        int gh = ph - 68;
        int cols = 2;
        int gap = 8;
        int cardW = (gw - gap) / cols;
        int cardH = 48;

        List<Module> modules = getFilteredModules();
        int rows = (modules.size() + cols - 1) / cols;
        int totalH = rows * (cardH + gap);
        float maxScroll = Math.max(0.0f, totalH - gh);
        scrollTarget = Math.max(0.0f, Math.min(maxScroll, scrollTarget));
        scrollCurrent = Math.max(0.0f, Math.min(maxScroll, scrollCurrent));

        RenderUtil.enableScissor(gx - 2, gy - 2, gw + 6, gh + 4);
        int baseDrawY = gy - Math.round(scrollCurrent);

        if (modules.isEmpty()) {
            fBody.drawCenteredString(I18nKoma.tr("NO_RESULTS", "No modules match your filter."),
                    gx + gw * 0.5f, gy + 44, ColorUtil.TEXT_DIM);
        }

        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            int col = i % cols;
            int row = i / cols;
            int cxCard = gx + col * (cardW + gap);
            int cyCard = baseDrawY + row * (cardH + gap);

            if (cyCard + cardH < gy - 4 || cyCard > gy + gh + 4) continue;

            boolean sel = (m == selectedModule);
            boolean hov = inside(mouseX, mouseY, cxCard, cyCard, cardW, cardH);
            boolean fav = KomaClient.INSTANCE.isFavorite(m.getId());

            float targetAnim = m.isEnabled() ? 1.0f : 0.0f;
            Float prevAnim = toggleAnim.get(m.getId());
            float curAnim = prevAnim != null ? prevAnim : targetAnim;
            curAnim += (targetAnim - curAnim) * Math.min(1.0f, dt * 14.0f);
            toggleAnim.put(m.getId(), curAnim);

            int bgTop = sel ? 0xF0162235 : (hov ? 0xEA141C2B : 0xDE0F1520);
            int bgBot = sel ? 0xF0101827 : 0xDE0C101A;
            int border = sel
                    ? ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.85f)
                    : (m.isEnabled() ? ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.34f) : ColorUtil.withAlpha(0xFFFFFF, 0.07f));

            RoundedShader.drawRoundedGradientBorder(cxCard, cyCard, cardW, cardH, 8.5f, bgTop, bgBot, sel ? 1.2f : 0.85f, border);

            // Active status dot
            int dotCol = m.isEnabled() ? ColorUtil.ACCENT_VIOLET : 0xFF334155;
            String dispName = I18nKoma.moduleName(m.getId(), m.getName());
            if (rtl) {
                RoundedShader.drawRounded(cxCard + cardW - 14, cyCard + 12, 4.5f, 4.5f, 2.25f, dotCol);
                fBody.drawRightString(dispName, cxCard + cardW - 22, cyCard + 8.5f,
                        m.isEnabled() ? 0xFFFFFFFF : ColorUtil.TEXT_PRIMARY);
                String meta = I18nKoma.category(m.getCategory());
                fSmall.drawRightString(meta, cxCard + cardW - 10, cyCard + 28, ColorUtil.TEXT_DIM);

                // Favorite star + Toggle switch on left side in RTL
                fSmall.drawString(fav ? "\u2605" : "\u2606", cxCard + 42, cyCard + 26,
                        fav ? 0xFFFBBF24 : ColorUtil.TEXT_DIM);
                RoundedShader.drawTogglePill(cxCard + 9, cyCard + 24, 26, 13, curAnim, ColorUtil.ACCENT_PURPLE);
            } else {
                RoundedShader.drawRounded(cxCard + 10, cyCard + 12, 4.5f, 4.5f, 2.25f, dotCol);
                fBody.drawString(dispName, cxCard + 19, cyCard + 8.5f,
                        m.isEnabled() ? 0xFFFFFFFF : ColorUtil.TEXT_PRIMARY);
                String meta = m.getKeyCode() == 0
                        ? m.getCategory().getDisplayName()
                        : ("[" + KeybindUtil.getKeyDisplayName(m.getKeyCode()) + "]");
                fSmall.drawString(meta, cxCard + 10, cyCard + 28,
                        m.getKeyCode() == 0 ? ColorUtil.TEXT_DIM : ColorUtil.ACCENT_SOFT);

                // Star + Toggle on right side
                fSmall.drawString(fav ? "\u2605" : "\u2606", cxCard + cardW - 50, cyCard + 26,
                        fav ? 0xFFFBBF24 : ColorUtil.TEXT_DIM);
                RoundedShader.drawTogglePill(cxCard + cardW - 35, cyCard + 24, 26, 13, curAnim, ColorUtil.ACCENT_PURPLE);
            }
        }
        RenderUtil.disableScissor();

        // Crisp scrollbar
        if (maxScroll > 1.0f) {
            int barX = gx + gw + 3;
            RoundedShader.drawRounded(barX, gy, 2.5f, gh, 1.25f, ColorUtil.withAlpha(0xFFFFFF, 0.06f));
            float thumbH = Math.max(26.0f, gh * (gh / (float) totalH));
            float thumbY = gy + (gh - thumbH) * (scrollCurrent / maxScroll);
            RoundedShader.drawRounded(barX, thumbY, 2.5f, thumbH, 1.25f, ColorUtil.ACCENT_VIOLET);
        }

        // Right/Left Inspector Drawer
        int ix = inspX();
        int iw = inspW();
        int iy = py + 56;
        int ih = ph - 68;

        RoundedShader.drawRoundedGradientBorder(ix, iy, iw, ih, 10.0f,
                ColorUtil.withAlpha(0x111827, 0.90f),
                ColorUtil.withAlpha(0x0B0F18, 0.94f),
                1.0f, ColorUtil.withAlpha(0xFFFFFF, 0.09f));

        if (selectedModule != null) {
            String title = I18nKoma.moduleName(selectedModule.getId(), selectedModule.getName());
            if (rtl) {
                fHead.drawRightString(title, ix + iw - 12, iy + 11, ColorUtil.ACCENT_SOFT);
            } else {
                fHead.drawString(title, ix + 12, iy + 11, ColorUtil.ACCENT_SOFT);
            }

            // Big active status pill button
            boolean en = selectedModule.isEnabled();
            String stLabel = en ? I18nKoma.tr("ACTIVE", "ACTIVE") : I18nKoma.tr("OFF", "OFF");
            RoundedShader.drawRoundedBorder(ix + 12, iy + 32, iw - 24, 20, 6.0f,
                    en ? ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, 0.85f) : 0xFF1A2232,
                    0.9f, en ? ColorUtil.ACCENT_SOFT : ColorUtil.withAlpha(0xFFFFFF, 0.11f));
            fSmall.drawCenteredString(stLabel, ix + iw * 0.5f, iy + 38, 0xFFFFFFFF);

            // Description
            fSmall.drawWrappedString(selectedModule.getDescription(), ix + 12, iy + 58, iw - 24,
                    ColorUtil.TEXT_MUTED, 2.0f);

            // Keybind Row
            int ky = iy + 94;
            Gui.drawRect(ix + 12, ky - 7, ix + iw - 12, ky - 6, ColorUtil.withAlpha(0xFFFFFF, 0.07f));
            String kLabel = bindingKey ? I18nKoma.tr("PRESS_KEY", "Press key...") : KeybindUtil.getKeyDisplayName(selectedModule.getKeyCode());
            if (rtl) {
                fSmall.drawRightString(I18nKoma.tr("KEYBIND", "Keybind"), ix + iw - 12, ky + 4.5f, ColorUtil.TEXT_PRIMARY);
                RoundedShader.drawRoundedBorder(ix + 12, ky, 78, 18, 5.5f,
                        bindingKey ? ColorUtil.ACCENT_PURPLE : 0xFF182030,
                        0.9f, bindingKey ? ColorUtil.ACCENT_SOFT : ColorUtil.withAlpha(0xFFFFFF, 0.12f));
                fMono.drawCenteredString(kLabel, ix + 51, ky + 5.2f, 0xFFFFFFFF);
            } else {
                fSmall.drawString(I18nKoma.tr("KEYBIND", "Keybind"), ix + 12, ky + 4.5f, ColorUtil.TEXT_PRIMARY);
                RoundedShader.drawRoundedBorder(ix + iw - 90, ky, 78, 18, 5.5f,
                        bindingKey ? ColorUtil.ACCENT_PURPLE : 0xFF182030,
                        0.9f, bindingKey ? ColorUtil.ACCENT_SOFT : ColorUtil.withAlpha(0xFFFFFF, 0.12f));
                fMono.drawCenteredString(kLabel, ix + iw - 51, ky + 5.2f, 0xFFFFFFFF);
            }

            // Module Settings
            int sy = ky + 28;
            for (ModuleSetting setting : selectedModule.getSettings()) {
                if (sy + 26 > iy + ih - 8) break;
                if (setting.getType() == ModuleSetting.Type.NUMBER) {
                    fSmall.drawString(setting.getLabel(), ix + 12, sy, ColorUtil.TEXT_PRIMARY);
                    String valTxt = setting.formatDisplayValue();
                    fMono.drawString(valTxt, ix + iw - 12 - fMono.getStringWidth(valTxt), sy, ColorUtil.ACCENT_SOFT);
                    float progress = (setting.getNumber() - setting.getMin())
                            / Math.max(0.0001f, setting.getMax() - setting.getMin());
                    RoundedShader.drawSliderBar(ix + 12, sy + 13, iw - 24, 4.5f,
                            progress, ColorUtil.ACCENT_PURPLE, ColorUtil.ACCENT_SOFT);
                    sy += 28;
                } else {
                    fSmall.drawString(setting.getLabel(), ix + 12, sy + 4.0f, ColorUtil.TEXT_PRIMARY);
                    if (setting.getType() == ModuleSetting.Type.BOOLEAN) {
                        RoundedShader.drawTogglePill(ix + iw - 38, sy + 2, 26, 13,
                                setting.getBoolean() ? 1.0f : 0.0f, ColorUtil.ACCENT_PURPLE);
                    } else if (setting.getType() == ModuleSetting.Type.COLOR) {
                        RoundedShader.drawRoundedBorder(ix + iw - 62, sy + 2, 50, 14, 4.5f,
                                setting.getColor(), 1.0f, 0xCCFFFFFF);
                    } else {
                        RoundedShader.drawRoundedBorder(ix + iw - 82, sy + 1, 70, 17, 5.0f,
                                0xFF182030, 0.9f, ColorUtil.withAlpha(0xFFFFFF, 0.14f));
                        fSmall.drawCenteredString(setting.formatDisplayValue(), ix + iw - 47, sy + 5.2f, 0xFFFFFFFF);
                    }
                    sy += 23;
                }
            }

            if (selectedModule.getSettings().isEmpty()) {
                fSmall.drawString(I18nKoma.tr("NO_SETTINGS", "No extra settings."), ix + 12, sy + 6, ColorUtil.TEXT_DIM);
            }
        }

        GlStateManager.popMatrix();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawNavItem(int x, int y, int w, int h, ResourceLocation icon, String filterKey,
                             String label, int count, int mouseX, int mouseY, String searchQ,
                             KomaFontRenderer fLabel, KomaFontRenderer fCount, boolean rtl) {
        boolean active = navFilter.equals(filterKey) && searchQ.trim().length() == 0;
        boolean hov = inside(mouseX, mouseY, x, y, w, h);

        if (active) {
            RoundedShader.drawRoundedGradientBorder(x, y, w, h, 7.0f,
                    ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.22f),
                    ColorUtil.withAlpha(ColorUtil.ACCENT_PURPLE, 0.16f),
                    1.0f, ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.65f));
            int indX = rtl ? (x + w - 4) : (x + 2);
            RoundedShader.drawRounded(indX, y + 6, 2.0f, h - 12, 1.0f, ColorUtil.ACCENT_VIOLET);
        } else if (hov) {
            RoundedShader.drawRounded(x, y, w, h, 7.0f, ColorUtil.withAlpha(0xFFFFFF, 0.05f));
        }

        String cTxt = Integer.toString(count);
        if (rtl) {
            if (icon != null) {
                IconRenderer.draw(icon, x + w - 20, y + (h - 11) * 0.5f, 11,
                        active ? ColorUtil.ACCENT_SOFT : ColorUtil.TEXT_MUTED);
                fLabel.drawRightString(label, x + w - 24, y + (h - fLabel.getHeight()) * 0.5f + 0.5f,
                        active ? 0xFFFFFFFF : ColorUtil.TEXT_MUTED);
            } else {
                fLabel.drawRightString(label, x + w - 10, y + (h - fLabel.getHeight()) * 0.5f + 0.5f,
                        active ? 0xFFFFFFFF : ColorUtil.TEXT_MUTED);
            }
            fCount.drawString(cTxt, x + 8, y + (h - fCount.getHeight()) * 0.5f + 0.5f,
                    active ? ColorUtil.ACCENT_SOFT : ColorUtil.TEXT_DIM);
        } else {
            if (icon != null) {
                IconRenderer.draw(icon, x + 9, y + (h - 11) * 0.5f, 11,
                        active ? ColorUtil.ACCENT_SOFT : ColorUtil.TEXT_MUTED);
                fLabel.drawString(label, x + 24, y + (h - fLabel.getHeight()) * 0.5f + 0.5f,
                        active ? 0xFFFFFFFF : ColorUtil.TEXT_MUTED);
            } else {
                fLabel.drawString(label, x + 10, y + (h - fLabel.getHeight()) * 0.5f + 0.5f,
                        active ? 0xFFFFFFFF : ColorUtil.TEXT_MUTED);
            }
            fCount.drawRightString(cTxt, x + w - 8, y + (h - fCount.getHeight()) * 0.5f + 0.5f,
                    active ? ColorUtil.ACCENT_SOFT : ColorUtil.TEXT_DIM);
        }
    }

    private void drawSidebarChip(int x, int y, int w, int h, ResourceLocation icon, String label,
                                 int borderCol, boolean primary, boolean hovered, KomaFontRenderer font, boolean rtl) {
        if (primary) {
            RoundedShader.drawRoundedGradientBorder(x, y, w, h, 7.0f,
                    hovered ? ColorUtil.ACCENT_VIOLET : ColorUtil.ACCENT_PURPLE,
                    ColorUtil.ACCENT_PURPLE, 1.0f, borderCol);
        } else {
            RoundedShader.drawRoundedBorder(x, y, w, h, 7.0f,
                    hovered ? ColorUtil.withAlpha(0x1E293B, 0.92f) : ColorUtil.withAlpha(0x121926, 0.85f),
                    0.9f, hovered ? ColorUtil.ACCENT_VIOLET : borderCol);
        }
        float isz = primary ? 11.5f : 10.0f;
        if (rtl) {
            IconRenderer.draw(icon, x + w - 18, y + (h - isz) * 0.5f, isz,
                    primary ? 0xFFFFFFFF : (hovered ? ColorUtil.ACCENT_SOFT : ColorUtil.TEXT_MUTED));
            font.drawRightString(label, x + w - 22, y + (h - font.getHeight()) * 0.5f + 0.5f,
                    primary || hovered ? 0xFFFFFFFF : ColorUtil.TEXT_PRIMARY);
        } else {
            IconRenderer.draw(icon, x + 8, y + (h - isz) * 0.5f, isz,
                    primary ? 0xFFFFFFFF : (hovered ? ColorUtil.ACCENT_SOFT : ColorUtil.TEXT_MUTED));
            font.drawString(label, x + 22, y + (h - font.getHeight()) * 0.5f + 0.5f,
                    primary || hovered ? 0xFFFFFFFF : ColorUtil.TEXT_PRIMARY);
        }
    }

    private String shortProfileName() {
        String p = KomaClient.INSTANCE.configManager.getActiveProfile();
        if ("default_profile".equals(p)) return "Default";
        if ("ranked_pvp".equals(p)) return "Ranked PvP";
        if ("bedwars".equals(p)) return "Bedwars";
        return "FPS Boost";
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        boolean rtl = I18nKoma.isRtl();
        int closeX = px + pw - 34;
        if (inside(mouseX, mouseY, closeX, py + 13, 22, 22)) {
            mc.displayGuiScreen(null);
            return;
        }
        int langX = closeX - 54;
        if (inside(mouseX, mouseY, langX, py + 13, 48, 22)) {
            I18nKoma.toggleLanguage();
            KomaClient.INSTANCE.notifications.push(
                    I18nKoma.isRtl() ? "\u0632\u0628\u0627\u0646 \u0641\u0627\u0631\u0633\u06cc" : "Language",
                    I18nKoma.isRtl() ? "\u0686\u06cc\u062f\u0645\u0627\u0646 \u0631\u0627\u0633\u062a\u200c\u0628\u0647\u200c\u0686\u067e \u0641\u0639\u0627\u0644 \u0634\u062f" : "Switched to English (LTR)",
                    ColorUtil.ACCENT_VIOLET);
            return;
        }

        int searchX = langX - 166 - 8;
        searchField.setFocused(inside(mouseX, mouseY, searchX, py + 13, 166, 22));

        // Sidebar navigation clicks
        int sbX = sidebarX();
        int navY = py + 56;
        if (inside(mouseX, mouseY, sbX + 10, navY, 120, 23)) {
            navFilter = FILTER_ALL; searchField.setText(""); scrollTarget = 0; bindingKey = false; return;
        }
        navY += 26;
        if (inside(mouseX, mouseY, sbX + 10, navY, 120, 23)) {
            navFilter = FILTER_FAV; searchField.setText(""); scrollTarget = 0; bindingKey = false; return;
        }
        navY += 36;
        for (ModuleCategory cat : ModuleCategory.values()) {
            if (inside(mouseX, mouseY, sbX + 10, navY, 120, 25)) {
                navFilter = cat.name();
                searchField.setText("");
                scrollTarget = 0;
                bindingKey = false;
                List<Module> list = getFilteredModules();
                selectedModule = list.isEmpty() ? null : list.get(0);
                return;
            }
            navY += 29;
        }

        // Bottom sidebar chips
        int btnY = py + ph - 122;
        if (inside(mouseX, mouseY, sbX + 10, btnY, 120, 22)) {
            ColorUtil.cycleTheme();
            KomaClient.INSTANCE.notifications.push(I18nKoma.tr("THEME", "Theme"), ColorUtil.getThemeName(), ColorUtil.ACCENT_VIOLET);
            return;
        }
        if (inside(mouseX, mouseY, sbX + 10, btnY + 26, 120, 22)) {
            KomaClient.INSTANCE.configManager.cycleProfile(
                    KomaClient.INSTANCE.moduleManager,
                    KomaClient.INSTANCE.hudManager,
                    KomaClient.INSTANCE.performanceManager);
            KomaClient.INSTANCE.notifications.push(I18nKoma.tr("PROFILE", "Profile"), shortProfileName(), ColorUtil.ACCENT_VIOLET);
            return;
        }
        if (inside(mouseX, mouseY, sbX + 10, btnY + 52, 120, 22)) {
            KomaClient.INSTANCE.performanceManager.cyclePreset();
            PerformanceModule perf = KomaClient.INSTANCE.moduleManager.getModule(PerformanceModule.class);
            if (perf != null) perf.pullFromManager();
            return;
        }
        if (inside(mouseX, mouseY, sbX + 10, btnY + 82, 120, 28)) {
            mc.displayGuiScreen(new HudEditorScreen());
            return;
        }

        // Module grid cards
        int gx = gridX();
        int gw = gridW();
        int gy = py + 56;
        int gh = ph - 68;
        int cols = 2;
        int gap = 8;
        int cardW = (gw - gap) / cols;
        int cardH = 48;
        int baseDrawY = gy - Math.round(scrollCurrent);

        if (inside(mouseX, mouseY, gx, gy, gw, gh)) {
            List<Module> modules = getFilteredModules();
            for (int i = 0; i < modules.size(); i++) {
                int cxCard = gx + (i % cols) * (cardW + gap);
                int cyCard = baseDrawY + (i / cols) * (cardH + gap);
                if (inside(mouseX, mouseY, cxCard, cyCard, cardW, cardH)) {
                    Module m = modules.get(i);
                    selectedModule = m;
                    bindingKey = false;
                    // Favorite star click
                    int starX = rtl ? (cxCard + 38) : (cxCard + cardW - 56);
                    if (inside(mouseX, mouseY, starX, cyCard + 20, 16, 20)) {
                        KomaClient.INSTANCE.toggleFavorite(m.getId());
                        return;
                    }
                    // Toggle switch click OR right-click toggles module
                    int togX = rtl ? (cxCard + 5) : (cxCard + cardW - 39);
                    if (inside(mouseX, mouseY, togX, cyCard + 19, 34, 22) || mouseButton == 1) {
                        m.toggle();
                        KomaClient.INSTANCE.notifications.push(
                                I18nKoma.moduleName(m.getId(), m.getName()),
                                m.isEnabled() ? I18nKoma.tr("ACTIVE", "Enabled") : I18nKoma.tr("OFF", "Disabled"),
                                m.isEnabled() ? ColorUtil.ACCENT_VIOLET : ColorUtil.TEXT_DIM);
                    }
                    return;
                }
            }
        }

        // Inspector drawer clicks
        int ix = inspX();
        int iw = inspW();
        int iy = py + 56;
        int ih = ph - 68;
        if (selectedModule != null && inside(mouseX, mouseY, ix, iy, iw, ih)) {
            if (inside(mouseX, mouseY, ix + 12, iy + 32, iw - 24, 20)) {
                selectedModule.toggle();
                return;
            }
            int ky = iy + 94;
            int kbX = rtl ? (ix + 12) : (ix + iw - 90);
            if (inside(mouseX, mouseY, kbX, ky, 78, 18)) {
                bindingKey = !bindingKey;
                return;
            }
            int sy = ky + 28;
            for (ModuleSetting setting : selectedModule.getSettings()) {
                if (sy + 26 > iy + ih - 8) break;
                if (setting.getType() == ModuleSetting.Type.NUMBER) {
                    if (inside(mouseX, mouseY, ix + 10, sy + 7, iw - 20, 16)) {
                        draggingSlider = setting;
                        dragSliderX = ix + 12;
                        dragSliderW = iw - 24;
                        float ratio = (mouseX - dragSliderX) / (float) Math.max(1, dragSliderW);
                        setting.setNumber(setting.getMin() + Math.max(0.0f, Math.min(1.0f, ratio)) * (setting.getMax() - setting.getMin()));
                        onSettingChanged();
                        return;
                    }
                    sy += 28;
                } else {
                    if (inside(mouseX, mouseY, ix + iw - 86, sy, 76, 19)) {
                        if (setting.getType() == ModuleSetting.Type.BOOLEAN) setting.toggleBoolean();
                        else if (setting.getType() == ModuleSetting.Type.MODE) setting.cycleMode();
                        else if (setting.getType() == ModuleSetting.Type.COLOR) setting.cycleColor();
                        onSettingChanged();
                        return;
                    }
                    sy += 23;
                }
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        draggingSlider = null;
        super.mouseReleased(mouseX, mouseY, state);
    }

    private void onSettingChanged() {
        if (selectedModule instanceof PerformanceModule) {
            KomaClient.INSTANCE.performanceManager.preset = PerformancePreset.CUSTOM;
            ((PerformanceModule) selectedModule).syncToManager();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (bindingKey && selectedModule != null) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_BACK || keyCode == Keyboard.KEY_DELETE) {
                selectedModule.setKeyCode(Keyboard.KEY_NONE);
            } else {
                selectedModule.setKeyCode(keyCode);
            }
            bindingKey = false;
            return;
        }
        if (searchField.textboxKeyTyped(typedChar, keyCode)) {
            scrollTarget = 0.0f;
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void onGuiClosed() {
        draggingSlider = null;
        KomaClient.INSTANCE.configManager.save(
                KomaClient.INSTANCE.moduleManager,
                KomaClient.INSTANCE.hudManager,
                KomaClient.INSTANCE.performanceManager);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
