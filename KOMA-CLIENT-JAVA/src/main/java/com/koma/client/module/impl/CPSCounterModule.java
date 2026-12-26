package com.koma.client.module.impl;

import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.module.ModuleSetting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Mouse;

/**
 * Circular ring-buffer CPS counter (128 slots per mouse button).
 * Avoids ArrayList<Long> boxing and eliminates GC churn during high-CPS PvP.
 */
public class CPSCounterModule extends Module {
    private static final int BUFFER_SIZE = 128;
    private static final int BUFFER_MASK = BUFFER_SIZE - 1;
    private static final long WINDOW_MS = 1000L;

    public final ModuleSetting showRight = addSetting(ModuleSetting.bool("show_rmb", "Show RMB", true));
    public final ModuleSetting drawBackground = addSetting(ModuleSetting.bool("bg", "Background Box", true));
    public final ModuleSetting separator = addSetting(ModuleSetting.mode("sep", "Separator", 0, " | ", " / ", " - "));

    private final long[] leftClicks = new long[BUFFER_SIZE];
    private final long[] rightClicks = new long[BUFFER_SIZE];
    private int leftHead = 0;
    private int rightHead = 0;
    private boolean lastLeftDown = false;
    private boolean lastRightDown = false;

    public CPSCounterModule() {
        super("cps_counter", "CPS Counter", ModuleCategory.COMBAT, "Tracks left and right clicks per second.", true, 0);
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        long now = System.currentTimeMillis();
        boolean leftDown = Mouse.isButtonDown(0);
        boolean rightDown = Mouse.isButtonDown(1);

        if (leftDown && !lastLeftDown) {
            leftClicks[leftHead] = now;
            leftHead = (leftHead + 1) & BUFFER_MASK;
        }
        if (rightDown && !lastRightDown) {
            rightClicks[rightHead] = now;
            rightHead = (rightHead + 1) & BUFFER_MASK;
        }
        lastLeftDown = leftDown;
        lastRightDown = rightDown;
    }

    private int countRecent(long[] buffer, long now) {
        int count = 0;
        for (int i = 0; i < BUFFER_SIZE; i++) {
            long t = buffer[i];
            if (t != 0L && (now - t) <= WINDOW_MS) {
                count++;
            }
        }
        return count;
    }

    public int getLeftCps() {
        return countRecent(leftClicks, System.currentTimeMillis());
    }

    public int getRightCps() {
        return countRecent(rightClicks, System.currentTimeMillis());
    }

    public String getDisplayText() {
        int left = getLeftCps();
        if (!showRight.getBoolean()) {
            return left + " CPS";
        }
        return left + separator.getMode() + getRightCps() + " CPS";
    }
}
