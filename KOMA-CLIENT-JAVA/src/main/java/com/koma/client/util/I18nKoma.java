package com.koma.client.util;

import com.koma.client.module.ModuleCategory;

import java.util.HashMap;
import java.util.Map;

/**
 * Bilingual English / Persian (Farsi) UI localization system with RTL state flag.
 */
public final class I18nKoma {
    public static final String LANG_EN = "en";
    public static final String LANG_FA = "fa";

    private static String activeLang = LANG_EN;
    private static final Map<String, String> FA = new HashMap<String, String>();

    static {
        // Navigation & UI
        FA.put("ALL", "\u0647\u0645\u0647");
        FA.put("FAVORITES", "\u0639\u0644\u0627\u0642\u0647\u200c\u0645\u0646\u062f\u06cc\u200c\u0647\u0627");
        FA.put("CATEGORIES", "\u062f\u0633\u062a\u0647\u200c\u0628\u0646\u062f\u06cc\u200c\u0647\u0627");
        FA.put("SEARCH", "\u062c\u0633\u062a\u062c\u0648\u06cc \u0645\u0627\u0698\u0648\u0644\u200c\u0647\u0627...");
        FA.put("HUD_EDITOR", "\u0648\u06cc\u0631\u0627\u06cc\u0634\u06af\u0631 HUD");
        FA.put("THEME", "\u062a\u0645 \u0631\u0646\u06af\u06cc");
        FA.put("PROFILE", "\u067e\u0631\u0648\u0641\u0627\u06cc\u0644");
        FA.put("PRESET", "\u062a\u0646\u0638\u06cc\u0645\u0627\u062a FPS");
        FA.put("KEYBIND", "\u06a9\u0644\u06cc\u062f \u0645\u06cc\u0627\u0646\u0628\u0631");
        FA.put("PRESS_KEY", "\u06cc\u06a9 \u06a9\u0644\u06cc\u062f \u0628\u0632\u0646\u06cc\u062f...");
        FA.put("ACTIVE", "\u0641\u0639\u0627\u0644");
        FA.put("OFF", "\u063a\u06cc\u0631\u0641\u0639\u0627\u0644");
        FA.put("ENABLED_LABEL", "\u0631\u0648\u0634\u0646");
        FA.put("NO_SETTINGS", "\u0627\u06cc\u0646 \u0645\u0627\u0698\u0648\u0644 \u062a\u0646\u0638\u06cc\u0645 \u0627\u0636\u0627\u0641\u0647\u200c\u0627\u06cc \u0646\u062f\u0627\u0631\u062f.");
        FA.put("SINGLEPLAYER", "\u062a\u06a9\u200c\u0646\u0641\u0631\u0647");
        FA.put("MULTIPLAYER", "\u0686\u0646\u062f\u0646\u0641\u0631\u0647");
        FA.put("CLICK_GUI", "\u067e\u0646\u0644 \u06a9\u0644\u0627\u06cc\u0646\u062a");
        FA.put("SETTINGS", "\u062a\u0646\u0638\u06cc\u0645\u0627\u062a");
        FA.put("PACKS", "\u0631\u06cc\u0633\u0648\u0631\u0633\u200c\u067e\u06a9");
        FA.put("EXIT", "\u062e\u0631\u0648\u062c \u0627\u0632 \u0628\u0627\u0632\u06cc");
        FA.put("NO_RESULTS", "\u0645\u0627\u0698\u0648\u0644\u06cc \u067e\u06cc\u062f\u0627 \u0646\u0634\u062f.");
        FA.put("RESET_LAYOUT", "\u0628\u0627\u0632\u0646\u0634\u0627\u0646\u06cc \u0686\u06cc\u062f\u0645\u0627\u0646");
        FA.put("SNAP_ON", "\u0634\u0628\u06a9\u0647: \u0631\u0648\u0634\u0646");
        FA.put("SNAP_OFF", "\u0634\u0628\u06a9\u0647: \u062e\u0627\u0645\u0648\u0634");
        FA.put("HUD_HELP", "\u06a9\u0634\u06cc\u062f\u0646: \u062c\u0627\u0628\u062c\u0627\u06cc\u06cc  \u00b7  \u0627\u0633\u06a9\u0631\u0648\u0644: \u0627\u0646\u062f\u0627\u0632\u0647  \u00b7  Shift+\u0627\u0633\u06a9\u0631\u0648\u0644: \u0634\u0641\u0627\u0641\u06cc\u062a  \u00b7  \u0631\u0627\u0633\u062a\u200c\u06a9\u0644\u06cc\u06a9: \u0645\u062e\u0641\u06cc");
        FA.put("MAIN_SUBTITLE", "\u0646\u0633\u062e\u0647 \u06f4.\u06f0  \u00b7  \u06a9\u0644\u0627\u06cc\u0646\u062a \u062d\u0631\u0641\u0647\u200c\u0627\u06cc 1.8.9");
        FA.put("BACK_TO_CHAT", "\u067e\u0627\u06a9 \u06a9\u0631\u062f\u0646");

        // Chat Tabs
        FA.put("TAB_ALL", "\u0647\u0645\u0647");
        FA.put("TAB_GLOBAL", "\u0639\u0645\u0648\u0645\u06cc");
        FA.put("TAB_PARTY", "\u067e\u0627\u0631\u062a\u06cc");
        FA.put("TAB_GUILD", "\u06af\u06cc\u0644\u062f");
        FA.put("TAB_PRIVATE", "\u062e\u0635\u0648\u0635\u06cc");
        FA.put("TAB_SYSTEM", "\u0633\u06cc\u0633\u062a\u0645");

        // Categories
        FA.put("CAT_COMBAT", "\u0645\u0628\u0627\u0631\u0632\u0647");
        FA.put("CAT_VISUALS", "\u0638\u0627\u0647\u0631\u06cc");
        FA.put("CAT_HUD", "\u0646\u0645\u0627\u06cc\u0634\u06af\u0631\u0647\u0627");
        FA.put("CAT_PERFORMANCE", "\u0628\u0647\u06cc\u0646\u0647\u200c\u0633\u0627\u0632\u06cc");
        FA.put("CAT_INTERFACE", "\u0631\u0627\u0628\u0637 \u06a9\u0627\u0631\u0628\u0631\u06cc");

        // Module display names
        FA.put("mod.fps_counter", "\u0634\u0645\u0627\u0631\u0646\u062f\u0647 FPS");
        FA.put("mod.cps_counter", "\u0634\u0645\u0627\u0631\u0646\u062f\u0647 CPS");
        FA.put("mod.cps_graph", "\u0646\u0645\u0648\u062f\u0627\u0631 CPS");
        FA.put("mod.ping_display", "\u0646\u0645\u0627\u06cc\u0634 \u067e\u06cc\u0646\u06af");
        FA.put("mod.combo_counter", "\u0634\u0645\u0627\u0631\u0646\u062f\u0647 \u06a9\u0645\u0628\u0648");
        FA.put("mod.reach_display", "\u0646\u0645\u0627\u06cc\u0634 \u0628\u0631\u062f \u0636\u0631\u0628\u0647");
        FA.put("mod.toggle_sprint", "\u062f\u0648\u06cc\u062f\u0646 \u062e\u0648\u062f\u06a9\u0627\u0631");
        FA.put("mod.toggle_sneak", "\u0646\u0634\u0633\u062a\u0646 \u062e\u0648\u062f\u06a9\u0627\u0631");
        FA.put("mod.target_hud", "\u067e\u0646\u0644 \u0647\u062f\u0641");
        FA.put("mod.damage_indicators", "\u0646\u0645\u0627\u06cc\u0634 \u0622\u0633\u06cc\u0628");
        FA.put("mod.custom_crosshair", "\u0646\u0634\u0627\u0646\u0647\u200c\u06af\u0631 \u0627\u062e\u062a\u0635\u0627\u0635\u06cc");
        FA.put("mod.zoom", "\u0632\u0648\u0645 \u0646\u0631\u0645");
        FA.put("mod.fullbright", "\u0631\u0648\u0634\u0646\u0627\u06cc\u06cc \u06a9\u0627\u0645\u0644");
        FA.put("mod.time_changer", "\u062a\u063a\u06cc\u06cc\u0631 \u0632\u0645\u0627\u0646 \u0647\u0648\u0627");
        FA.put("mod.no_bob", "\u062d\u0630\u0641 \u0644\u0631\u0632\u0634 \u062f\u0633\u062a");
        FA.put("mod.block_overlay", "\u062d\u0627\u0634\u06cc\u0647 \u0628\u0644\u0627\u06a9");
        FA.put("mod.low_fire", "\u0622\u062a\u0634 \u06a9\u0648\u062a\u0627\u0647");
        FA.put("mod.hurt_cam", "\u062d\u0630\u0641 \u0644\u0631\u0632\u0634 \u0636\u0631\u0628\u0647");
        FA.put("mod.clear_water", "\u0622\u0628 \u0634\u0641\u0627\u0641");
        FA.put("mod.fog_color", "\u0631\u0646\u06af \u0645\u0647 \u0622\u0633\u0645\u0627\u0646");
        FA.put("mod.keystrokes", "\u0646\u0645\u0627\u06cc\u0634 \u06a9\u0644\u06cc\u062f\u0647\u0627");
        FA.put("mod.armor_hud", "\u0646\u0645\u0627\u06cc\u0634 \u0632\u0631\u0647");
        FA.put("mod.potion_hud", "\u0646\u0645\u0627\u06cc\u0634 \u0627\u0641\u06a9\u062a\u200c\u0647\u0627");
        FA.put("mod.coordinates_hud", "\u0645\u062e\u062a\u0635\u0627\u062a");
        FA.put("mod.direction_hud", "\u0642\u0637\u0628\u200c\u0646\u0645\u0627");
        FA.put("mod.server_ip", "\u0622\u06cc\u200c\u067e\u06cc \u0633\u0631\u0648\u0631");
        FA.put("mod.clock", "\u0633\u0627\u0639\u062a");
        FA.put("mod.memory_hud", "\u0645\u0635\u0631\u0641 \u0631\u0645");
        FA.put("mod.waypoints", "\u0646\u0642\u0637\u0647 \u0646\u0634\u0627\u0646");
        FA.put("mod.arrow_counter", "\u0634\u0645\u0627\u0631\u0646\u062f\u0647 \u062a\u06cc\u0631");
        FA.put("mod.gapple_counter", "\u0633\u06cc\u0628 \u0637\u0644\u0627\u06cc\u06cc");
        FA.put("mod.potion_counter", "\u0634\u0645\u0627\u0631\u0646\u062f\u0647 \u067e\u0648\u0634\u0646");
        FA.put("mod.speed_hud", "\u0633\u0631\u0639\u062a \u062d\u0631\u06a9\u062a");
        FA.put("mod.saturation_hud", "\u0633\u06cc\u0631\u06cc \u063a\u0630\u0627");
        FA.put("mod.pack_display", "\u0646\u0627\u0645 \u0631\u06cc\u0633\u0648\u0631\u0633\u200c\u067e\u06a9");
        FA.put("mod.session_timer", "\u0632\u0645\u0627\u0646 \u0628\u0627\u0632\u06cc");
        FA.put("mod.boss_bar", "\u0646\u0648\u0627\u0631 \u0628\u0627\u0633");
        FA.put("mod.custom_chat", "\u0686\u062a \u062a\u0628\u200c\u0628\u0646\u062f\u06cc\u200c\u0634\u062f\u0647");
        FA.put("mod.auto_gg", "\u0627\u0631\u0633\u0627\u0644 \u062e\u0648\u062f\u06a9\u0627\u0631 GG");
        FA.put("mod.scoreboard", "\u0627\u0633\u06a9\u0648\u0631\u0628\u0631\u062f \u0645\u062f\u0631\u0646");
        FA.put("mod.notifications", "\u0627\u0639\u0644\u0627\u0646\u200c\u0647\u0627");
        FA.put("mod.auto_text", "\u067e\u06cc\u0627\u0645 \u0633\u0631\u06cc\u0639");
        FA.put("mod.performance", "\u0645\u0648\u062a\u0648\u0631 \u0628\u0647\u06cc\u0646\u0647\u200c\u0633\u0627\u0632\u06cc");
    }

    private I18nKoma() {}

    public static void setLanguage(String lang) {
        if (LANG_FA.equalsIgnoreCase(lang)) activeLang = LANG_FA;
        else activeLang = LANG_EN;
    }

    public static String getLanguage() {
        return activeLang;
    }

    public static boolean isRtl() {
        return LANG_FA.equals(activeLang);
    }

    public static void toggleLanguage() {
        activeLang = isRtl() ? LANG_EN : LANG_FA;
    }

    public static String tr(String key, String englishFallback) {
        if (isRtl()) {
            String v = FA.get(key);
            if (v != null) return v;
        }
        return englishFallback;
    }

    public static String category(ModuleCategory cat) {
        if (cat == ModuleCategory.COMBAT) return tr("CAT_COMBAT", "Combat");
        if (cat == ModuleCategory.VISUALS) return tr("CAT_VISUALS", "Visuals");
        if (cat == ModuleCategory.HUD) return tr("CAT_HUD", "HUD");
        if (cat == ModuleCategory.PERFORMANCE) return tr("CAT_PERFORMANCE", "Performance");
        return tr("CAT_INTERFACE", "Interface");
    }

    public static String moduleName(String id, String englishName) {
        return tr("mod." + id, englishName);
    }
}
