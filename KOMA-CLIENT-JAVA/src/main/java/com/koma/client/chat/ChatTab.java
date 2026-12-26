package com.koma.client.chat;

import com.koma.client.util.I18nKoma;

/**
 * Built-in chat channel tabs for the KOMA modern tabbed chat system.
 */
public enum ChatTab {
    ALL("TAB_ALL", "All", 0xFF38BDF8),
    GLOBAL("TAB_GLOBAL", "Global", 0xFFE2E8F0),
    PARTY("TAB_PARTY", "Party", 0xFF38BDF8),
    GUILD("TAB_GUILD", "Guild", 0xFF34D399),
    PRIVATE("TAB_PRIVATE", "PM", 0xFFFBBF24),
    SYSTEM("TAB_SYSTEM", "System", 0xFF94A3B8);

    private final String i18nKey;
    private final String fallback;
    private final int accentColor;

    ChatTab(String i18nKey, String fallback, int accentColor) {
        this.i18nKey = i18nKey;
        this.fallback = fallback;
        this.accentColor = accentColor;
    }

    public String getLabel() {
        return I18nKoma.tr(i18nKey, fallback);
    }

    public int getAccentColor() {
        return accentColor;
    }

    public static ChatTab classify(String plainText) {
        if (plainText == null) return SYSTEM;
        String low = plainText.toLowerCase();
        if (low.startsWith("party >") || low.startsWith("[party]") || low.startsWith("[p]") || low.contains("the party")) {
            return PARTY;
        }
        if (low.startsWith("guild >") || low.startsWith("[guild]") || low.startsWith("[g]") || low.contains("joined the guild")) {
            return GUILD;
        }
        if (low.startsWith("from ") || low.startsWith("to ") || low.startsWith("[pm]") || low.contains("whispers to you")
                || low.contains("whispered to") || low.contains("-> you") || low.contains("you ->")) {
            return PRIVATE;
        }
        if (low.startsWith("[koma]") || low.startsWith("unknown command") || low.startsWith("cannot ")
                || low.contains("joined the game") || low.contains("left the game") || low.contains("has connected")
                || low.contains("has disconnected") || low.startsWith("server ")) {
            return SYSTEM;
        }
        return GLOBAL;
    }
}
