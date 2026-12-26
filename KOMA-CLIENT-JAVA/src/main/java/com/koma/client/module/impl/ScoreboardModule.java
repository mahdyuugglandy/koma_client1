package com.koma.client.module.impl;

import com.koma.client.gui.font.KomaFontRenderer;
import com.koma.client.gui.font.KomaFonts;
import com.koma.client.gui.shader.RoundedShader;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import com.koma.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Sleek modern rounded glass sidebar scoreboard with optional hiding of red numbers.
 */
public class ScoreboardModule extends Module {
    public final ModuleSetting hideScore = addSetting(ModuleSetting.bool("numbers", "Hide Numbers", true));
    public final ModuleSetting hideAll = addSetting(ModuleSetting.bool("hide", "Hide Scoreboard", false));
    public final ModuleSetting opacity = addSetting(ModuleSetting.number("opacity", "Glass Opacity", 0.72f, 0.0f, 0.95f, 0.05f, ""));

    public ScoreboardModule() {
        super("scoreboard", "Scoreboard", ModuleCategory.INTERFACE,
                "Replaces the sidebar scoreboard with a sleek glass card (no red numbers).", true, 0);
    }

    @SubscribeEvent
    public void onOverlayPost(RenderGameOverlayEvent.Post event) {
        if (!isEnabled() || event.type != RenderGameOverlayEvent.ElementType.EXPERIENCE) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || hideAll.getBoolean()) return;

        Scoreboard board = mc.theWorld.getScoreboard();
        ScoreObjective obj = board.getObjectiveInDisplaySlot(1);
        if (obj == null) return;

        Collection<Score> raw = board.getSortedScores(obj);
        List<Score> list = new ArrayList<Score>();
        for (Score s : raw) {
            if (s != null && s.getPlayerName() != null && !s.getPlayerName().startsWith("#")) {
                list.add(s);
            }
        }
        if (list.size() > 15) {
            list = list.subList(list.size() - 15, list.size());
        }
        Collections.reverse(list);

        KomaFontRenderer fBody = KomaFonts.body();
        KomaFontRenderer fMono = KomaFonts.mono();
        String title = obj.getDisplayName();
        float maxW = fBody.getStringWidth(title) + 18.0f;

        List<String> lines = new ArrayList<String>(list.size());
        for (Score s : list) {
            ScorePlayerTeam team = board.getPlayersTeam(s.getPlayerName());
            String line = ScorePlayerTeam.formatPlayerName(team, s.getPlayerName());
            lines.add(line);
            float lw = fBody.getStringWidth(line) + 18.0f + (hideScore.getBoolean() ? 0.0f : 22.0f);
            if (lw > maxW) maxW = lw;
        }

        ScaledResolution sr = event.resolution;
        float rowH = 11.0f;
        float boxH = (lines.size() + 1) * rowH + 10.0f;
        float bx = sr.getScaledWidth() - maxW - 6.0f;
        float by = sr.getScaledHeight() * 0.5f - boxH * 0.5f;

        float a = opacity.getNumber();
        if (a > 0.02f) {
            float effA = Math.max(0.92f, a);
            RoundedShader.drawRoundedBorder(bx, by, maxW, boxH, 7.0f,
                    ColorUtil.withAlpha(0x0B0F17, effA), 0.9f, ColorUtil.withAlpha(0xFFFFFF, 0.14f));
        }

        fBody.drawCenteredStringWithShadow(title, bx + maxW * 0.5f, by + 5.0f, 0xFFFFFFFF);
        float cy = by + 5.0f + rowH;
        for (int i = 0; i < lines.size(); i++) {
            fBody.drawStringWithShadow(lines.get(i), bx + 7.0f, cy, ColorUtil.TEXT_PRIMARY);
            if (!hideScore.getBoolean()) {
                fMono.drawRightString(Integer.toString(list.get(i).getScorePoints()), bx + maxW - 7.0f, cy, ColorUtil.ACCENT_SOFT);
            }
            cy += rowH;
        }
    }
}
