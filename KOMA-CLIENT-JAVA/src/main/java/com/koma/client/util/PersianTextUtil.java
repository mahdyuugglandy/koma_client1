package com.koma.client.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pure Java 8 Persian (Farsi) & Arabic contextual letter shaper + BiDi visual reorderer.
 *
 * Converts logical UTF-8 Persian/Arabic strings into connected Unicode Presentation Forms
 * and reorders mixed RTL/LTR segments so numbers, English words, IPs, and Minecraft
 * section color codes (§) render cleanly right-to-left inside Minecraft 1.8.9.
 */
public final class PersianTextUtil {
    // [isolated, final, initial, medial]
    private static final Map<Character, char[]> FORMS = new HashMap<Character, char[]>();
    private static final Set<Character> RIGHT_JOIN_ONLY = new HashSet<Character>();
    private static final Set<Character> ALL_SHAPED = new HashSet<Character>();

    static {
        // Core Arabic/Persian letters
        put('\u0621', '\uFE80', '\uFE80', '\uFE80', '\uFE80', true);  // ء
        put('\u0622', '\uFE81', '\uFE82', '\uFE81', '\uFE82', true);  // آ
        put('\u0623', '\uFE83', '\uFE84', '\uFE83', '\uFE84', true);  // أ
        put('\u0624', '\uFE85', '\uFE86', '\uFE85', '\uFE86', true);  // ؤ
        put('\u0625', '\uFE87', '\uFE88', '\uFE87', '\uFE88', true);  // إ
        put('\u0626', '\uFE89', '\uFE8A', '\uFE8B', '\uFE8C', false); // ئ
        put('\u0627', '\uFE8D', '\uFE8E', '\uFE8D', '\uFE8E', true);  // ا
        put('\u0628', '\uFE8F', '\uFE90', '\uFE91', '\uFE92', false); // ب
        put('\u0629', '\uFE93', '\uFE94', '\uFE93', '\uFE94', true);  // ة
        put('\u062A', '\uFE95', '\uFE96', '\uFE97', '\uFE98', false); // ت
        put('\u062B', '\uFE99', '\uFE9A', '\uFE9B', '\uFE9C', false); // ث
        put('\u062C', '\uFE9D', '\uFE9E', '\uFE9F', '\uFEA0', false); // ج
        put('\u062D', '\uFEA1', '\uFEA2', '\uFEA3', '\uFEA4', false); // ح
        put('\u062E', '\uFEA5', '\uFEA6', '\uFEA7', '\uFEA8', false); // خ
        put('\u062F', '\uFEA9', '\uFEAA', '\uFEA9', '\uFEAA', true);  // د
        put('\u0630', '\uFEAB', '\uFEAC', '\uFEAB', '\uFEAC', true);  // ذ
        put('\u0631', '\uFEAD', '\uFEAE', '\uFEAD', '\uFEAE', true);  // ر
        put('\u0632', '\uFEAF', '\uFEB0', '\uFEAF', '\uFEB0', true);  // ز
        put('\u0633', '\uFEB1', '\uFEB2', '\uFEB3', '\uFEB4', false); // س
        put('\u0634', '\uFEB5', '\uFEB6', '\uFEB7', '\uFEB8', false); // ش
        put('\u0635', '\uFEB9', '\uFEBA', '\uFEBB', '\uFEBC', false); // ص
        put('\u0636', '\uFEBD', '\uFEBE', '\uFEBF', '\uFEC0', false); // ض
        put('\u0637', '\uFEC1', '\uFEC2', '\uFEC3', '\uFEC4', false); // ط
        put('\u0638', '\uFEC5', '\uFEC6', '\uFEC7', '\uFEC8', false); // ظ
        put('\u0639', '\uFEC9', '\uFECA', '\uFECB', '\uFECC', false); // ع
        put('\u063A', '\uFECD', '\uFECE', '\uFECF', '\uFED0', false); // غ
        put('\u0640', '\u0640', '\u0640', '\u0640', '\u0640', false); // ـ tatweel
        put('\u0641', '\uFED1', '\uFED2', '\uFED3', '\uFED4', false); // ف
        put('\u0642', '\uFED5', '\uFED6', '\uFED7', '\uFED8', false); // ق
        put('\u0643', '\uFED9', '\uFEDA', '\uFEDB', '\uFEDC', false); // ك
        put('\u0644', '\uFEDD', '\uFEDE', '\uFEDF', '\uFEE0', false); // ل
        put('\u0645', '\uFEE1', '\uFEE2', '\uFEE3', '\uFEE4', false); // م
        put('\u0646', '\uFEE5', '\uFEE6', '\uFEE7', '\uFEE8', false); // ن
        put('\u0647', '\uFEE9', '\uFEEA', '\uFEEB', '\uFEEC', false); // ه
        put('\u0648', '\uFEED', '\uFEEE', '\uFEED', '\uFEEE', true);  // و
        put('\u0649', '\uFEEF', '\uFEF0', '\uFEEF', '\uFEF0', true);  // ى
        put('\u064A', '\uFEF1', '\uFEF2', '\uFEF3', '\uFEF4', false); // ي

        // Persian-specific letters
        put('\u067E', '\uFB56', '\uFB57', '\uFB58', '\uFB59', false); // پ
        put('\u0686', '\uFB7A', '\uFB7B', '\uFB7C', '\uFB7D', false); // چ
        put('\u0698', '\uFB8A', '\uFB8B', '\uFB8A', '\uFB8B', true);  // ژ
        put('\u06A9', '\uFB8E', '\uFB8F', '\uFB90', '\uFB91', false); // ک
        put('\u06AF', '\uFB92', '\uFB93', '\uFB94', '\uFB95', false); // گ
        put('\u06CC', '\uFBFC', '\uFBFD', '\uFBFE', '\uFBFF', false); // ی
        put('\u06C0', '\uFBA4', '\uFBA5', '\uFBA4', '\uFBA5', true);  // ۀ

        // Register Lam-Alef ligatures as shaped glyphs
        ALL_SHAPED.add('\uFEF5'); ALL_SHAPED.add('\uFEF6'); // لآ
        ALL_SHAPED.add('\uFEF7'); ALL_SHAPED.add('\uFEF8'); // لأ
        ALL_SHAPED.add('\uFEF9'); ALL_SHAPED.add('\uFEFA'); // لإ
        ALL_SHAPED.add('\uFEFB'); ALL_SHAPED.add('\uFEFC'); // لا
        ALL_SHAPED.add('\u200C'); // ZWNJ
    }

    private PersianTextUtil() {}

    private static void put(char base, char iso, char fin, char ini, char med, boolean rightOnly) {
        FORMS.put(base, new char[] { iso, fin, ini, med });
        ALL_SHAPED.add(iso);
        ALL_SHAPED.add(fin);
        ALL_SHAPED.add(ini);
        ALL_SHAPED.add(med);
        if (rightOnly) RIGHT_JOIN_ONLY.add(base);
    }

    /**
     * Returns all Unicode characters (Presentation Forms + punctuation) that should be
     * baked into the Vazirmatn glyph atlas.
     */
    public static Set<Character> getAllAtlasChars() {
        Set<Character> chars = new HashSet<Character>(ALL_SHAPED);
        for (char c = 0x060C; c <= 0x060C; c++) chars.add(c);
        chars.add('\u061B'); // ؛
        chars.add('\u061F'); // ؟
        chars.add('\u066A'); // ٪
        chars.add('\u066B');
        chars.add('\u066C');
        // Persian/Arabic digits
        for (char c = '\u06F0'; c <= '\u06F9'; c++) chars.add(c);
        for (char c = '\u0660'; c <= '\u0669'; c++) chars.add(c);
        // Common base letters just in case
        for (Character base : FORMS.keySet()) chars.add(base);
        // Common punctuation used in Persian UI
        chars.add('\u00AB'); // «
        chars.add('\u00BB'); // »
        chars.add('\u00B7'); // ·
        chars.add('\u2022'); // •
        chars.add('\u2013'); // –
        chars.add('\u2014'); // —
        chars.add('\u00B0'); // °
        chars.add('\u00D7'); // ×
        chars.add('\u2026'); // …
        return chars;
    }

    public static boolean isArabicOrPersianChar(char c) {
        return (c >= 0x0600 && c <= 0x06FF)
                || (c >= 0x0750 && c <= 0x077F)
                || (c >= 0xFB50 && c <= 0xFDFF)
                || (c >= 0xFE70 && c <= 0xFEFF);
    }

    public static boolean containsRtl(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (isArabicOrPersianChar(c) && !(c >= 0x06F0 && c <= 0x06F9) && !(c >= 0x0660 && c <= 0x0669)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTransparent(char c) {
        // Diacritics / harakat
        return (c >= 0x064B && c <= 0x065F) || c == 0x0670;
    }

    private static boolean canJoinLeft(char c) {
        return FORMS.containsKey(c) && !RIGHT_JOIN_ONLY.contains(c);
    }

    private static boolean canJoinRight(char c) {
        return FORMS.containsKey(c);
    }

    private static char lamAlefLigature(char alef, boolean prevJoinsLeft) {
        if (alef == '\u0622') return prevJoinsLeft ? '\uFEF6' : '\uFEF5';
        if (alef == '\u0623') return prevJoinsLeft ? '\uFEF8' : '\uFEF7';
        if (alef == '\u0625') return prevJoinsLeft ? '\uFEFA' : '\uFEF9';
        return prevJoinsLeft ? '\uFEFC' : '\uFEFB';
    }

    private static char mirrorBracket(char c) {
        if (c == '(') return ')';
        if (c == ')') return '(';
        if (c == '[') return ']';
        if (c == ']') return '[';
        if (c == '{') return '}';
        if (c == '}') return '{';
        if (c == '\u00AB') return '\u00BB';
        if (c == '\u00BB') return '\u00AB';
        return c;
    }

    /**
     * Shapes Arabic/Persian characters into connected Presentation Forms and reorders
     * the string visually for left-to-right OpenGL glyph drawing.
     * Preserves Minecraft § color codes and LTR substrings (English, numbers, IPs).
     */
    public static String shapeAndReorder(String input) {
        if (input == null || input.isEmpty()) return "";
        if (!containsRtl(input)) return input;

        // Pass 1: Shape Persian/Arabic letters contextually, storing parallel active § color codes
        int n = input.length();
        char[] shapedChars = new char[n];
        char[] shapedColors = new char[n];
        int sLen = 0;
        char currentColor = 'r';

        for (int i = 0; i < n; i++) {
            char c = input.charAt(i);
            if (c == '\u00a7' && i + 1 < n) {
                char code = Character.toLowerCase(input.charAt(i + 1));
                if ("0123456789abcdefr".indexOf(code) >= 0) {
                    currentColor = code;
                }
                i++;
                continue;
            }
            if (c == '\u200C' || c == '\u200D' || c == '\u200F' || c == '\u200E') {
                continue;
            }
            if (isTransparent(c)) {
                continue;
            }

            boolean joinPrev = false;
            for (int p = i - 1; p >= 0; p--) {
                char pc = input.charAt(p);
                if (isTransparent(pc)) continue;
                if (p > 0 && input.charAt(p - 1) == '\u00a7') { p--; continue; }
                if (pc == '\u200C') { joinPrev = false; break; }
                joinPrev = canJoinLeft(pc);
                break;
            }

            if (c == '\u0644' && i + 1 < n) {
                char next = input.charAt(i + 1);
                if (next == '\u0622' || next == '\u0623' || next == '\u0625' || next == '\u0627') {
                    shapedChars[sLen] = lamAlefLigature(next, joinPrev);
                    shapedColors[sLen] = currentColor;
                    sLen++;
                    i++;
                    continue;
                }
            }

            char[] forms = FORMS.get(c);
            if (forms == null) {
                shapedChars[sLen] = c;
                shapedColors[sLen] = currentColor;
                sLen++;
                continue;
            }

            boolean joinNext = false;
            if (!RIGHT_JOIN_ONLY.contains(c)) {
                for (int q = i + 1; q < n; q++) {
                    char qc = input.charAt(q);
                    if (isTransparent(qc)) continue;
                    if (qc == '\u00a7' && q + 1 < n) { q++; continue; }
                    if (qc == '\u200C') { joinNext = false; break; }
                    joinNext = canJoinRight(qc);
                    break;
                }
            }

            if (joinPrev && joinNext) shapedChars[sLen] = forms[3];
            else if (joinPrev) shapedChars[sLen] = forms[1];
            else if (joinNext) shapedChars[sLen] = forms[2];
            else shapedChars[sLen] = forms[0];
            shapedColors[sLen] = currentColor;
            sLen++;
        }

        // Pass 2: Split into LTR & RTL runs carrying each char's exact § color code
        List<int[]> runRanges = new ArrayList<int[]>(); // [start, end, isRtl(1/0)]
        int i = 0;
        while (i < sLen) {
            if (isLtrCore(shapedChars[i])) {
                int start = i;
                while (i < sLen) {
                    char ch = shapedChars[i];
                    if (isLtrCore(ch) || ((ch == '.' || ch == ':' || ch == '/' || ch == '-' || ch == '_' || ch == '+' || ch == '%')
                            && i + 1 < sLen && isLtrCore(shapedChars[i + 1]))) {
                        i++;
                    } else {
                        break;
                    }
                }
                runRanges.add(new int[] { start, i, 0 });
            } else {
                int start = i;
                while (i < sLen && !isLtrCore(shapedChars[i])) {
                    i++;
                }
                runRanges.add(new int[] { start, i, 1 });
            }
        }

        // Pass 3: Emit runs right-to-left, emitting § color transitions accurately
        StringBuilder out = new StringBuilder(sLen + 16);
        char lastCol = '\0';
        for (int r = runRanges.size() - 1; r >= 0; r--) {
            int[] range = runRanges.get(r);
            int start = range[0];
            int end = range[1];
            boolean rtl = range[2] == 1;
            if (rtl) {
                for (int k = end - 1; k >= start; k--) {
                    if (shapedColors[k] != lastCol) {
                        out.append('\u00a7').append(shapedColors[k]);
                        lastCol = shapedColors[k];
                    }
                    out.append(mirrorBracket(shapedChars[k]));
                }
            } else {
                for (int k = start; k < end; k++) {
                    if (shapedColors[k] != lastCol) {
                        out.append('\u00a7').append(shapedColors[k]);
                        lastCol = shapedColors[k];
                    }
                    out.append(shapedChars[k]);
                }
            }
        }
        return out.toString();
    }

    private static boolean isLtrCore(char c) {
        return (c >= 'A' && c <= 'Z')
                || (c >= 'a' && c <= 'z')
                || (c >= '0' && c <= '9')
                || (c >= '\u06F0' && c <= '\u06F9')
                || (c >= '\u0660' && c <= '\u0669');
    }

    /**
     * Converts Latin ASCII digits to Persian digits when desired.
     */
    public static String toPersianDigits(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append((char) ('\u06F0' + (c - '0')));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
