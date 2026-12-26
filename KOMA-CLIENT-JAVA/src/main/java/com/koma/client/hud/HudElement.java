package com.koma.client.hud;

/**
 * Stores normalized position (0..100%), scale, opacity, and visibility for a draggable HUD element.
 */
public class HudElement {
    public final String id;
    public final String label;
    public final int baseWidth;
    public final int baseHeight;
    public final float defaultX;
    public final float defaultY;

    public float xPercent;
    public float yPercent;
    public float scale;
    public float opacity;
    public boolean visible;

    public HudElement(String id, String label, float xPercent, float yPercent,
                      int baseWidth, int baseHeight, float scale, float opacity, boolean visible) {
        this.id = id;
        this.label = label;
        this.defaultX = xPercent;
        this.defaultY = yPercent;
        this.xPercent = xPercent;
        this.yPercent = yPercent;
        this.baseWidth = baseWidth;
        this.baseHeight = baseHeight;
        this.scale = scale;
        this.opacity = opacity;
        this.visible = visible;
    }

    public void reset() {
        this.xPercent = defaultX;
        this.yPercent = defaultY;
        this.scale = 1.0f;
        this.opacity = 0.92f;
        this.visible = true;
    }
}
