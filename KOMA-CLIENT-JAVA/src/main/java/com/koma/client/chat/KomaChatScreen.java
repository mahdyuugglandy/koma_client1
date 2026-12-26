package com.koma.client.chat;

import com.koma.client.KomaClient;
import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.impl.CustomChatModule;
import com.koma.client.util.ColorUtil;
import com.koma.client.util.I18nKoma;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Mouse;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.util.List;

/**
 * Modern tabbed chat screen extending GuiChat so vanilla Tab-completion,
 * command history (Up/Down), slash commands, and sending all work seamlessly.
 */
public class KomaChatScreen extends GuiChat {
    private float tabsBaseY = 0;
    private float tabsBaseX = 8;
    private final float[] tabX = new float[ChatTab.values().length];
    private final float[] tabW = new float[ChatTab.values().length];
    private float clearBtnX = 0;
    private float clearBtnW = 36;
    private String lastCopied = null;
    private long lastCopiedAt = 0L;

    public KomaChatScreen() {
        super();
    }

    public KomaChatScreen(String defaultText) {
        super(defaultText);
    }

    @Override
    public void handleMouseInput() throws IOException {
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            KomaClient.INSTANCE.chatManager.scroll(wheel > 0 ? 2 : -2);
        }
        super.handleMouseInput();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        CustomChatModule mod = KomaClient.INSTANCE.moduleManager.getModule(CustomChatModule.class);
        ChatManager cm = KomaClient.INSTANCE.chatManager;
        ScaledResolution sr = new ScaledResolution(mc);
        int sh = sr.getScaledHeight();

        // Draw our sleek glass chat input pill right over the vanilla black bar
        int barX = 4;
        int barY = sh - 18;
        int barW = width - 8;
        int barH = 15;
        RoundedShader.drawRoundedBorder(barX, barY, barW, barH, 5.0f,
                0xE60B0F17, 1.0f, ColorUtil.withAlpha(ColorUtil.ACCENT_VIOLET, 0.72f));

        // Draw clickable chat tabs bar directly above the chat feed
        float chatW = mod != null ? mod.getChatWidthPx(sr.getScaledWidth()) : 320.0f;
        float chatBottomY = sh - 24.0f;
        int visibleLines = mod != null ? mod.maxLines.getInt() : 12;
        float lineH = 12.0f;
        float panelH = Math.min(sh - 64.0f, visibleLines * lineH + 10.0f);
        tabsBaseX = 6.0f;
        tabsBaseY = Math.max(10.0f, chatBottomY - panelH - 22.0f);

        // Render active chat stream in open/interactive mode
        if (mod != null && mod.isEnabled()) {
            mod.renderOverlay(sr, true);
        }

        // Tabs bar
        KomaFontRenderer fSmall = KomaFonts.small();
        KomaFontRenderer fMono = KomaFonts.mono();
        ChatTab active = cm.getActiveTab();
        ChatTab[] tabs = ChatTab.values();

        float cx = tabsBaseX;
        for (int i = 0; i < tabs.length; i++) {
            ChatTab t = tabs[i];
            boolean isSel = (t == active);
            int u = cm.getUnread(t);
            String label = t.getLabel();
            float tw = Math.max(30.0f, fSmall.getStringWidth(label) + 14.0f + (u > 0 ? 12.0f : 0.0f));
            tabX[i] = cx;
            tabW[i] = tw;

            boolean hov = mouseX >= cx && mouseX <= cx + tw && mouseY >= tabsBaseY && mouseY <= tabsBaseY + 17.0f;
            int fill = isSel
                    ? ColorUtil.withAlpha(t.getAccentColor(), 0.24f)
                    : (hov ? 0xD81B2232 : 0xC80D111A);
            int border = isSel
                    ? ColorUtil.withAlpha(t.getAccentColor(), 0.85f)
                    : (hov ? ColorUtil.withAlpha(0xFFFFFF, 0.22f) : ColorUtil.withAlpha(0xFFFFFF, 0.09f));

            RoundedShader.drawRoundedBorder(cx, tabsBaseY, tw, 17.0f, 5.5f, fill, isSel ? 1.1f : 0.8f, border);
            if (isSel) {
                RoundedShader.drawRounded(cx + 6.0f, tabsBaseY + 14.8f, tw - 12.0f, 1.5f, 0.75f, t.getAccentColor());
            }

            float lx = cx + 7.0f;
            fSmall.drawString(label, lx, tabsBaseY + (17.0f - fSmall.getHeight()) * 0.5f + 0.5f,
                    isSel ? 0xFFFFFFFF : ColorUtil.TEXT_MUTED);

            if (u > 0 && !isSel) {
                String badge = u > 9 ? "9+" : Integer.toString(u);
                float bw = Math.max(10.0f, fMono.getStringWidth(badge) + 5.0f);
                RoundedShader.drawRounded(cx + tw - bw - 3.0f, tabsBaseY + 3.5f, bw, 10.0f, 5.0f, 0xFFEF4444);
                fMono.drawCenteredString(badge, cx + tw - bw * 0.5f - 3.0f, tabsBaseY + 4.3f, 0xFFFFFFFF);
            }
            cx += tw + 4.0f;
        }

        // Clear active tab chip on right end of tab row
        String clr = I18nKoma.tr("BACK_TO_CHAT", "Clear");
        clearBtnW = Math.max(34.0f, fSmall.getStringWidth(clr) + 12.0f);
        clearBtnX = Math.max(cx + 4.0f, tabsBaseX + chatW - clearBtnW);
        boolean clrHov = mouseX >= clearBtnX && mouseX <= clearBtnX + clearBtnW
                && mouseY >= tabsBaseY && mouseY <= tabsBaseY + 17.0f;
        RoundedShader.drawRoundedBorder(clearBtnX, tabsBaseY, clearBtnW, 17.0f, 5.5f,
                clrHov ? 0xD83A1822 : 0xC80D111A, 0.8f, clrHov ? 0xCCEF4444 : ColorUtil.withAlpha(0xFFFFFF, 0.09f));
        fSmall.drawCenteredString(clr, clearBtnX + clearBtnW * 0.5f,
                tabsBaseY + (17.0f - fSmall.getHeight()) * 0.5f + 0.5f,
                clrHov ? 0xFFFCA5A5 : ColorUtil.TEXT_MUTED);

        // Toast confirmation when copying a line
        if (lastCopied != null && (System.currentTimeMillis() - lastCopiedAt) < 1600L) {
            String note = "Copied!";
            float nw = fSmall.getStringWidth(note) + 14.0f;
            RoundedShader.drawRoundedBorder(tabsBaseX + chatW - nw, barY - 17.0f, nw, 14.0f, 5.0f,
                    0xE60B2620, 0.9f, 0xFF34D399);
            fSmall.drawCenteredString(note, tabsBaseX + chatW - nw * 0.5f, barY - 13.5f, 0xFF6EE7B7);
        }

        // Render vanilla inputField cleanly inside our rounded input pill (keeps Tab-complete intact)
        if (this.inputField != null) {
            this.inputField.xPosition = 10;
            this.inputField.yPosition = sh - 14;
            this.inputField.setEnableBackgroundDrawing(false);
            this.inputField.drawTextBox();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        ChatManager cm = KomaClient.INSTANCE.chatManager;
        ChatTab[] tabs = ChatTab.values();

        // Click on tab pill
        if (mouseY >= tabsBaseY && mouseY <= tabsBaseY + 17.0f) {
            for (int i = 0; i < tabs.length; i++) {
                if (mouseX >= tabX[i] && mouseX <= tabX[i] + tabW[i]) {
                    cm.setActiveTab(tabs[i]);
                    return;
                }
            }
            if (mouseX >= clearBtnX && mouseX <= clearBtnX + clearBtnW) {
                cm.clearActiveTab();
                return;
            }
        }

        // Right-click inside chat feed copies the hovered message text to clipboard
        if (mouseButton == 1) {
            ScaledResolution sr = new ScaledResolution(mc);
            CustomChatModule mod = KomaClient.INSTANCE.moduleManager.getModule(CustomChatModule.class);
            if (mod != null) {
                String hit = mod.getMessageAt(sr, mouseX, mouseY);
                if (hit != null && !hit.isEmpty()) {
                    try {
                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(hit), null);
                        lastCopied = hit;
                        lastCopiedAt = System.currentTimeMillis();
                    } catch (Throwable ignored) {}
                    return;
                }
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void onGuiClosed() {
        KomaClient.INSTANCE.chatManager.resetScroll();
        super.onGuiClosed();
    }
}
