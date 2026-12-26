package com.koma.client.module;

/**
 * Typed module setting supporting boolean toggles, numeric sliders, mode cycles,
 * and color preset cycles inside KomaClickGui and JSON persistence.
 */
public class ModuleSetting {
    public enum Type {
        BOOLEAN,
        NUMBER,
        MODE,
        COLOR
    }

    private final String id;
    private final String label;
    private final Type type;

    private boolean boolValue;
    private float numberValue;
    private float min;
    private float max;
    private float step;
    private String suffix = "";

    private String[] modes;
    private int modeIndex;

    private int[] colors;
    private int colorIndex;

    private ModuleSetting(String id, String label, Type type) {
        this.id = id;
        this.label = label;
        this.type = type;
    }

    public static ModuleSetting bool(String id, String label, boolean defaultValue) {
        ModuleSetting s = new ModuleSetting(id, label, Type.BOOLEAN);
        s.boolValue = defaultValue;
        return s;
    }

    public static ModuleSetting number(String id, String label, float defaultValue, float min, float max, float step, String suffix) {
        ModuleSetting s = new ModuleSetting(id, label, Type.NUMBER);
        s.numberValue = defaultValue;
        s.min = min;
        s.max = max;
        s.step = step;
        s.suffix = suffix != null ? suffix : "";
        return s;
    }

    public static ModuleSetting mode(String id, String label, int defaultIndex, String... options) {
        ModuleSetting s = new ModuleSetting(id, label, Type.MODE);
        s.modes = options;
        s.modeIndex = Math.max(0, Math.min(options.length - 1, defaultIndex));
        return s;
    }

    public static ModuleSetting color(String id, String label, int defaultIndex, int... argbColors) {
        ModuleSetting s = new ModuleSetting(id, label, Type.COLOR);
        s.colors = argbColors;
        s.colorIndex = Math.max(0, Math.min(argbColors.length - 1, defaultIndex));
        return s;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public Type getType() { return type; }

    public boolean getBoolean() { return boolValue; }
    public void setBoolean(boolean value) { this.boolValue = value; }
    public void toggleBoolean() { this.boolValue = !this.boolValue; }

    public float getNumber() { return numberValue; }
    public int getInt() { return Math.round(numberValue); }
    public float getMin() { return min; }
    public float getMax() { return max; }
    public float getStep() { return step; }
    public String getSuffix() { return suffix; }

    public void setNumber(float value) {
        float clamped = Math.max(min, Math.min(max, value));
        if (step > 0.0f) {
            clamped = Math.round(clamped / step) * step;
            clamped = Math.max(min, Math.min(max, clamped));
        }
        this.numberValue = clamped;
    }

    public void stepNumber(int dir) {
        setNumber(numberValue + dir * step);
    }

    public String getMode() {
        return modes != null && modes.length > 0 ? modes[modeIndex] : "";
    }

    public int getModeIndex() {
        return modeIndex;
    }

    public void cycleMode() {
        if (modes != null && modes.length > 0) {
            modeIndex = (modeIndex + 1) % modes.length;
        }
    }

    public int getColor() {
        return colors != null && colors.length > 0 ? colors[colorIndex] : 0xFFA855F7;
    }

    public void cycleColor() {
        if (colors != null && colors.length > 0) {
            colorIndex = (colorIndex + 1) % colors.length;
        }
    }

    public String formatDisplayValue() {
        switch (type) {
            case BOOLEAN:
                return boolValue ? "ON" : "OFF";
            case NUMBER:
                if (step >= 1.0f) {
                    return Math.round(numberValue) + suffix;
                }
                return String.format("%.1f%s", numberValue, suffix);
            case MODE:
                return getMode();
            case COLOR:
                return String.format("#%06X", getColor() & 0x00FFFFFF);
            default:
                return "";
        }
    }

    public String serialize() {
        switch (type) {
            case BOOLEAN:
                return Boolean.toString(boolValue);
            case NUMBER:
                return Float.toString(numberValue);
            case MODE:
                return Integer.toString(modeIndex);
            case COLOR:
                return Integer.toString(colorIndex);
            default:
                return "";
        }
    }

    public void deserialize(String raw) {
        try {
            switch (type) {
                case BOOLEAN:
                    boolValue = Boolean.parseBoolean(raw);
                    break;
                case NUMBER:
                    setNumber(Float.parseFloat(raw));
                    break;
                case MODE:
                    if (modes != null && modes.length > 0) {
                        modeIndex = Math.max(0, Math.min(modes.length - 1, Integer.parseInt(raw)));
                    }
                    break;
                case COLOR:
                    if (colors != null && colors.length > 0) {
                        colorIndex = Math.max(0, Math.min(colors.length - 1, Integer.parseInt(raw)));
                    }
                    break;
                default:
                    break;
            }
        } catch (Exception ignored) {
            // Keep default value if config entry is malformed
        }
    }
}
