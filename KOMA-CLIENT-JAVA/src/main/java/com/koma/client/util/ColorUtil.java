package com.koma.client.util;

/**
 * Refined modern theme palette (default: Arctic Sky — crisp, high-contrast, non-purple).
 */
public final class ColorUtil {
    public static final int CANVAS_BG = 0xFF080B10;
    public static final int PANEL_BG = 0xF40C1018;
    public static final int PANEL_ELEVATED = 0xFF131924;
    public static final int PANEL_CARD = 0xEE111722;
    public static final int BORDER_SUBTLE = 0xFF222B3B;
    public static final int TEXT_PRIMARY = 0xFFF1F5F9;
    public static final int TEXT_MUTED = 0xFF94A3B8;
    public static final int TEXT_DIM = 0xFF64748B;
    public static final int STATUS_WARN = 0xFFF59E0B;
    public static final int STATUS_ERROR = 0xFFEF4444;
    public static final int STATUS_OK = 0xFF22C55E;

    public static final String[] THEME_NAMES = new String[] {
        "Arctic Sky", "Platinum", "Emerald", "Crimson", "Solar Gold", "Violet"
    };
    private static final int[] THEME_PRIMARY = new int[] {
        0xFF0284C7, 0xFF475569, 0xFF059669, 0xFFDC2626, 0xFFD97706, 0xFF7C3AED
    };
    private static final int[] THEME_BRIGHT = new int[] {
        0xFF38BDF8, 0xFFE2E8F0, 0xFF34D399, 0xFFF87171, 0xFFFBBF24, 0xFFA855F7
    };
    private static final int[] THEME_SOFT = new int[] {
        0xFF7DD3FC, 0xFFF8FAFC, 0xFF6EE7B7, 0xFFFCA5A5, 0xFFFDE68A, 0xFFC084FC
    };

    private static int activeTheme = 0;

    public static int ACCENT_PURPLE = THEME_PRIMARY[0];
    public static int ACCENT_VIOLET = THEME_BRIGHT[0];
    public static int ACCENT_SOFT = THEME_SOFT[0];

    private ColorUtil() {}

    public static void setThemeIndex(int index) {
        activeTheme = Math.max(0, Math.min(THEME_NAMES.length - 1, index));
        ACCENT_PURPLE = THEME_PRIMARY[activeTheme];
        ACCENT_VIOLET = THEME_BRIGHT[activeTheme];
        ACCENT_SOFT = THEME_SOFT[activeTheme];
    }

    public static int getThemeIndex() {
        return activeTheme;
    }

    public static String getThemeName() {
        return THEME_NAMES[activeTheme];
    }

    public static void cycleTheme() {
        setThemeIndex((activeTheme + 1) % THEME_NAMES.length);
    }

    public static int withAlpha(int argbOrRgb, float alpha) {
        float clamped = Math.max(0.0f, Math.min(1.0f, alpha));
        int a = Math.round(clamped * 255.0f);
        return (a << 24) | (argbOrRgb & 0x00FFFFFF);
    }

    public static int lerpColor(int c1, int c2, float t) {
        float k = Math.max(0.0f, Math.min(1.0f, t));
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = Math.round(a1 + (a2 - a1) * k);
        int r = Math.round(r1 + (r2 - r1) * k);
        int g = Math.round(g1 + (g2 - g1) * k);
        int b = Math.round(b1 + (b2 - b1) * k);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
