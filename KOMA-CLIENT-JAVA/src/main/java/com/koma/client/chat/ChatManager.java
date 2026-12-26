package com.koma.client.chat;

import com.koma.client.util.PersianTextUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Manages per-tab chat history, duplicate stacking, timestamps, unread counts,
 * and RTL Persian detection for the KOMA modern tabbed chat overlay.
 */
public final class ChatManager {
    private static final int MAX_HISTORY = 240;
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm");

    public static final class ChatEntry {
        public final String formattedText;
        public final String plainText;
        public final String timestamp;
        public final long createdAtMs;
        public final ChatTab tab;
        public final boolean isRtl;
        public int count;

        ChatEntry(String formattedText, String plainText, String timestamp, ChatTab tab) {
            this.formattedText = formattedText;
            this.plainText = plainText;
            this.timestamp = timestamp;
            this.createdAtMs = System.currentTimeMillis();
            this.tab = tab;
            this.isRtl = PersianTextUtil.containsRtl(plainText);
            this.count = 1;
        }
    }

    private final Map<ChatTab, List<ChatEntry>> buckets = new EnumMap<ChatTab, List<ChatEntry>>(ChatTab.class);
    private final Map<ChatTab, Integer> unread = new EnumMap<ChatTab, Integer>(ChatTab.class);
    private ChatTab activeTab = ChatTab.ALL;
    private int scrollOffset = 0;

    public ChatManager() {
        for (ChatTab tab : ChatTab.values()) {
            buckets.put(tab, new ArrayList<ChatEntry>());
            unread.put(tab, 0);
        }
    }

    public synchronized ChatTab getActiveTab() {
        return activeTab;
    }

    public synchronized void setActiveTab(ChatTab tab) {
        if (tab == null) return;
        this.activeTab = tab;
        this.unread.put(tab, 0);
        this.scrollOffset = 0;
    }

    public synchronized int getUnread(ChatTab tab) {
        Integer v = unread.get(tab);
        return v == null ? 0 : v;
    }

    public synchronized int getScrollOffset() {
        return scrollOffset;
    }

    public synchronized void scroll(int delta) {
        List<ChatEntry> list = buckets.get(activeTab);
        int max = Math.max(0, list.size() - 1);
        scrollOffset = Math.max(0, Math.min(max, scrollOffset + delta));
    }

    public synchronized void resetScroll() {
        scrollOffset = 0;
    }

    public synchronized void clearActiveTab() {
        buckets.get(activeTab).clear();
        unread.put(activeTab, 0);
        scrollOffset = 0;
    }

    public synchronized void addMessage(String formatted, String plain, boolean stackDuplicates) {
        if (plain == null || plain.trim().isEmpty()) return;
        ChatTab classified = ChatTab.classify(plain);
        String ts = TIME_FMT.format(new Date());

        appendToBucket(ChatTab.ALL, formatted, plain, ts, classified, stackDuplicates);
        if (classified != ChatTab.ALL) {
            appendToBucket(classified, formatted, plain, ts, classified, stackDuplicates);
            if (activeTab != classified && activeTab != ChatTab.ALL) {
                unread.put(classified, Math.min(99, getUnread(classified) + 1));
            }
        }
    }

    private void appendToBucket(ChatTab bucket, String formatted, String plain, String ts,
                                ChatTab classified, boolean stackDuplicates) {
        List<ChatEntry> list = buckets.get(bucket);
        if (stackDuplicates && !list.isEmpty()) {
            ChatEntry last = list.get(list.size() - 1);
            if (last.plainText.equals(plain) && (System.currentTimeMillis() - last.createdAtMs) < 30000L) {
                last.count++;
                return;
            }
        }
        list.add(new ChatEntry(formatted, plain, ts, classified));
        if (list.size() > MAX_HISTORY) {
            list.remove(0);
        }
    }

    public synchronized List<ChatEntry> snapshotActive() {
        return new ArrayList<ChatEntry>(buckets.get(activeTab));
    }

    public synchronized String getQuickPrefix(ChatTab tab) {
        if (tab == ChatTab.PARTY) return "/pc ";
        if (tab == ChatTab.GUILD) return "/gc ";
        return "";
    }
}
