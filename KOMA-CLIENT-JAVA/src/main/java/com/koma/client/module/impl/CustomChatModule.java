package com.koma.client.module.impl;

import com.koma.client.KomaClient;
import com.koma.client.chat.ChatManager;
import com.koma.client.chat.ChatTab;
import com.koma.client.chat.KomaChatScreen;
import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

/**
 * Modern Tabbed Custom Chat with Persian RTL rendering, clickable channel tabs,
 * unread counters, duplicate message stacking, timestamps, and crisp SDF glass styling.
 */
public class CustomChatModule extends Module {
    public final ModuleSetting showTabs = addSetting(ModuleSetting.bool("tabs", "Chat Tabs", true));
    public final ModuleSetting timestamps = addSetting(ModuleSetting.bool("time", "Timestamps", true));
    public final ModuleSetting stackDups = addSetting(ModuleSetting.bool("stack", "Stack Duplicates", true));
    public final ModuleSetting maxLines = addSetting(ModuleSetting.number("lines", "Visible Lines", 11, 5, 18, 1, ""));
    public final ModuleSetting chatWidth = addSetting(ModuleSetting.number("width", "Chat Width", 320, 220, 440, 10, "px"));
    public final ModuleSetting bgOpacity = addSetting(ModuleSetting.number("opacity", "Glass Opacity", 0.62f, 0.0f, 0.95f, 0.05f, ""));
    public final ModuleSetting fadeSeconds = addSetting(ModuleSetting.number("fade", "Fade Time", 10, 4, 25, 1, "s"));

    public CustomChatModule() {
        super("custom_chat", "Tabbed Chat", ModuleCategory.INTERFACE,
                "Modern glass chat with channel tabs, Persian RTL, timestamps, and stacking.", true, 0);
    }

    public float getChatWidthPx(int scaledScreenW) {
        return Math.min(scaledScreenW - 24.0f, chatWidth.getNumber());
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (event.type == 2 || event.message == null) return;
        String formatted = event.message.getFormattedText();
        String plain = event.message.getUnformattedText();
        KomaClient.INSTANCE.chatManager.addMessage(formatted, plain, stackDups.getBoolean());
    }

    @SubscribeEvent
    public void onRenderVanillaChat(RenderGameOverlayEvent.Pre event) {
        if (!isEnabled() || event.type != RenderGameOverlayEvent.ElementType.CHAT) return;
        event.setCanceled(true);
        Minecraft mc = Minecraft.getMinecraft();
        boolean open = mc.currentScreen instanceof KomaChatScreen;
        if (!open) {
            renderOverlay(event.resolution, false);
        }
    }

    public void renderOverlay(ScaledResolution sr, boolean interactiveOpen) {
        ChatManager cm = KomaClient.INSTANCE.chatManager;
        List<ChatManager.ChatEntry> all = cm.snapshotActive();
        int sh = sr.getScaledHeight();
        int sw = sr.getScaledWidth();
        float widthPx = getChatWidthPx(sw);
        float baseX = 6.0f;
        float bottomY = sh - 24.0f;
        float lineH = 12.0f;
        int limit = maxLines.getInt();
        int scroll = interactiveOpen ? cm.getScrollOffset() : 0;

        long now = System.currentTimeMillis();
        long fadeMs = fadeSeconds.getInt() * 1000L;

        // Collect visible entries from bottom up
        int endIdx = Math.max(0, all.size() - scroll);
        int startIdx = Math.max(0, endIdx - limit);

        KomaFontRenderer fBody = KomaFonts.body();
        KomaFontRenderer fMono = KomaFonts.mono();

        int visibleCount = 0;
        for (int i = startIdx; i < endIdx; i++) {
            ChatManager.ChatEntry e = all.get(i);
            long age = now - e.createdAtMs;
            if (interactiveOpen || age < fadeMs) visibleCount++;
        }

        if (visibleCount == 0 && !interactiveOpen) return;

        float bgAlpha = bgOpacity.getNumber();
        float boxH = Math.max(22.0f, (interactiveOpen ? limit : visibleCount) * lineH + 8.0f);
        float boxY = Math.max(30.0f, bottomY - boxH);

        if (bgAlpha > 0.02f || interactiveOpen) {
            float effA = interactiveOpen ? Math.max(0.76f, bgAlpha) : bgAlpha;
            RoundedShader.drawRoundedBorder(baseX, boxY, widthPx, boxH, 7.0f,
                    ColorUtil.withAlpha(0x0B0F17, effA),
                    interactiveOpen ? 1.0f : 0.7f,
                    interactiveOpen ? ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.45f) : ColorUtil.withAlpha(0xFFFFFF, 0.08f * effA));
        }

        float drawY = bottomY - 6.0f - lineH;
        for (int i = endIdx - 1; i >= startIdx; i--) {
            ChatManager.ChatEntry e = all.get(i);
            long age = now - e.createdAtMs;
            float fade = 1.0f;
            if (!interactiveOpen) {
                if (age >= fadeMs) continue;
                if (age > fadeMs - 1500L) {
                    fade = Math.max(0.0f, (fadeMs - age) / 1500.0f);
                }
            }
            if (drawY < boxY + 2.0f) break;

            // Subtle channel accent bar on active ALL tab
            if (cm.getActiveTab() == ChatTab.ALL && e.tab != ChatTab.GLOBAL && e.tab != ChatTab.ALL) {
                RoundedShader.drawRounded(baseX + 3.0f, drawY + 2.0f, 1.8f, lineH - 4.0f, 0.9f,
                        ColorUtil.withAlpha(e.tab.getAccentColor(), fade * 0.9f));
            }

            float textX = baseX + 8.0f;
            if (timestamps.getBoolean() && !e.isRtl) {
                String ts = e.timestamp;
                fMono.drawString(ts, textX, drawY + 1.5f, ColorUtil.withAlpha(0x64748B, fade));
                textX += fMono.getStringWidth(ts) + 5.0f;
            }

            String suffix = (e.count > 1) ? (" \u00a77[x" + e.count + "]") : "";
            String line = e.formattedText + suffix;

            if (e.isRtl) {
                // Right-aligned native Persian Vazirmatn rendering inside chat panel!
                float rightEdge = baseX + widthPx - 8.0f;
                fBody.drawRightStringWithShadow(line, rightEdge, drawY + 0.5f, ColorUtil.withAlpha(0xF1F5F9, fade));
            } else {
                // Trim very long non-RTL lines gracefully to fit box width
                String disp = line;
                float avail = widthPx - (textX - baseX) - 8.0f;
                if (fBody.getStringWidth(disp) > avail && disp.length() > 12) {
                    while (disp.length() > 8 && fBody.getStringWidth(disp + "...") > avail) {
                        disp = disp.substring(0, disp.length() - 1);
                    }
                    disp = disp + "...";
                }
                fBody.drawStringWithShadow(disp, textX, drawY + 1.0f, ColorUtil.withAlpha(0xF1F5F9, fade));
            }

            drawY -= lineH;
        }
    }

    public String getMessageAt(ScaledResolution sr, int mouseX, int mouseY) {
        ChatManager cm = KomaClient.INSTANCE.chatManager;
        List<ChatManager.ChatEntry> all = cm.snapshotActive();
        int sh = sr.getScaledHeight();
        int sw = sr.getScaledWidth();
        float widthPx = getChatWidthPx(sw);
        float baseX = 6.0f;
        float bottomY = sh - 24.0f;
        float lineH = 12.0f;
        if (mouseX < baseX || mouseX > baseX + widthPx) return null;

        int idxFromBottom = (int) ((bottomY - 6.0f - mouseY) / lineH);
        int endIdx = Math.max(0, all.size() - cm.getScrollOffset());
        int target = endIdx - 1 - idxFromBottom;
        if (target >= 0 && target < all.size()) {
            return all.get(target).plainText;
        }
        return null;
    }
}
